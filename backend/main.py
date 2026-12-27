"""API REST Caftan Élégance. Lancer : uvicorn main:app --host 0.0.0.0 --port 8000"""
import os
import uuid
from contextlib import asynccontextmanager
from datetime import date, datetime, time, timedelta
from typing import Annotated, Literal

from fastapi import Depends, FastAPI, Header, HTTPException
from pydantic import BaseModel, Field
from sqlalchemy import func, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session

import models as m
from database import Base, SessionLocal, engine
from securite import (admin, creer_jeton, empreinte, get_db, hacher, utilisateur, verifier)

# Statuts qui bloquent le caftan sur la période
ACTIFS = ("CONFIRMEE", "ANNULATION_DEMANDEE")
DELAI_ANNULATION = timedelta(hours=48)


def initialiser():
    """Crée les tables, le compte admin et quelques données de démonstration."""
    Base.metadata.create_all(engine)
    with SessionLocal.begin() as db:
        if not db.scalar(select(m.User).where(m.User.role == "ADMIN")):
            db.add(m.User(nom="Administrateur", role="ADMIN", telephone="0600000000",
                          email=os.getenv("ADMIN_EMAIL", "admin@caftan.ma"),
                          mot_de_passe=hacher(os.getenv("ADMIN_PASSWORD", "Admin1234"))))
        if not db.scalar(select(m.Category)):
            mariage, soiree, fete = m.Category(nom="Mariage"), m.Category(nom="Soirée"), m.Category(nom="Fête")
            db.add_all([mariage, soiree, fete])
            db.add_all([
                m.Caftan(nom="Caftan Royal", description="Caftan traditionnel avec broderie dorée.",
                         categorie=mariage, couleur="Bordeaux", taille="M", prix_jour=350),
                m.Caftan(nom="Caftan Émeraude", description="Caftan vert élégant avec finition artisanale.",
                         categorie=soiree, couleur="Vert", taille="S", prix_jour=400),
                m.Caftan(nom="Caftan Élégance", description="Caftan raffiné pour vos occasions spéciales.",
                         categorie=fete, couleur="Bleu", taille="L", prix_jour=450),
            ])


@asynccontextmanager
async def lifespan(_):
    initialiser()
    yield


app = FastAPI(title="Caftan Élégance", lifespan=lifespan)

EMAIL = r"^[^@\s]+@[^@\s]+\.[^@\s]+$"
TEL = r"^\+?[0-9 ]{8,20}$"


class Inscription(BaseModel):
    nom: str = Field(min_length=2, max_length=100)
    email: str = Field(pattern=EMAIL, max_length=150)
    telephone: str = Field(pattern=TEL)
    mot_de_passe: str = Field(min_length=8, max_length=100)


class Connexion(BaseModel):
    email: str
    mot_de_passe: str


class Profil(BaseModel):
    nom: str = Field(min_length=2, max_length=100)
    telephone: str = Field(pattern=TEL)
    adresse: str = Field(default="", max_length=255)


class CategorieIn(BaseModel):
    nom: str = Field(min_length=2, max_length=80)


class CaftanIn(BaseModel):
    nom: str = Field(min_length=2, max_length=120)
    description: str = Field(default="", max_length=2000)
    categorie_id: int
    couleur: str = Field(min_length=2, max_length=50)
    taille: Literal["XS", "S", "M", "L", "XL", "XXL"]
    prix_jour: int = Field(gt=0, le=100000)
    photo: str = Field(default="", max_length=1_500_000)
    disponible: bool = True
    # Liste complète des photos, la première est la principale. None = ne rien changer.
    photos: list[Annotated[str, Field(min_length=1, max_length=1_500_000)]] | None = Field(default=None, max_length=6)


class ReservationIn(BaseModel):
    caftan_id: int
    date_debut: date
    date_fin: date
    mode_paiement: Literal["BOUTIQUE", "ELECTRONIQUE"]
    mode_livraison: Literal["RETRAIT", "DOMICILE"]
    adresse: str = Field(default="", max_length=255)
    telephone: str = Field(default="", max_length=30)


def user_json(u):
    return {"id": u.id, "nom": u.nom, "email": u.email, "telephone": u.telephone,
            "adresse": u.adresse, "role": u.role}


def caftan_json(c):
    return {"id": c.id, "nom": c.nom, "description": c.description, "categorie_id": c.categorie_id,
            "categorie": c.categorie.nom, "couleur": c.couleur, "taille": c.taille,
            "prix_jour": c.prix_jour, "photo": c.photo, "disponible": c.disponible}


def debut_reel(r):
    return datetime.combine(r.date_debut, time.min)


def reservation_json(r):
    return {"id": r.id, "numero": r.numero, "caftan_id": r.caftan_id, "caftan": r.caftan.nom,
            "cliente": r.user.nom, "telephone": r.livraison.telephone or r.user.telephone,
            "date_debut": r.date_debut.isoformat(), "date_fin": r.date_fin.isoformat(),
            "prix_total": r.prix_total, "statut": r.statut,
            "mode_paiement": r.paiement.mode, "mode_livraison": r.livraison.mode,
            "adresse": r.livraison.adresse}


def appliquer(c, d):
    """Recopie les champs reçus dans le caftan, photos comprises."""
    for cle, valeur in d.model_dump(exclude={"photos", "photo"}).items():
        setattr(c, cle, valeur)
    if d.photos is not None:
        c.photos = [m.Photo(position=i, image=image) for i, image in enumerate(d.photos)]
        c.photo = d.photos[0] if d.photos else ""
    elif d.photo:
        c.photo = d.photo
        c.photos = [m.Photo(position=0, image=d.photo)]


def trouver(db, modele, ident):
    objet = db.get(modele, ident)
    if not objet or getattr(objet, "archive", False):
        raise HTTPException(404, "Élément introuvable.")
    return objet


def chevauchement(db, caftan_id, debut, fin):
    """Deux périodes se chevauchent si chacune commence avant la fin de l'autre."""
    return db.scalar(select(m.Reservation).where(
        m.Reservation.caftan_id == caftan_id, m.Reservation.statut.in_(ACTIFS),
        m.Reservation.date_debut <= fin, m.Reservation.date_fin >= debut).limit(1))


def controler_dates(debut, fin):
    if debut < date.today():
        raise HTTPException(422, "La date de début est déjà passée.")
    if fin < debut:
        raise HTTPException(422, "La date de fin précède la date de début.")
    if (fin - debut).days >= 30:
        raise HTTPException(422, "Une location dure 30 jours au maximum.")


# ---------- Comptes ----------
@app.post("/auth/inscription", status_code=201)
def inscription(d: Inscription, db: Session = Depends(get_db)):
    u = m.User(nom=d.nom.strip(), email=d.email.lower(), telephone=d.telephone,
               mot_de_passe=hacher(d.mot_de_passe))
    db.add(u)
    try:
        db.flush()
    except IntegrityError:
        raise HTTPException(409, "Cette adresse e-mail est déjà utilisée.")
    jeton = creer_jeton(db, u)
    db.commit()
    return {"jeton": jeton, "utilisateur": user_json(u)}


@app.post("/auth/connexion")
def connexion(d: Connexion, db: Session = Depends(get_db)):
    u = db.scalar(select(m.User).where(m.User.email == d.email.strip().lower()))
    if not u or not verifier(d.mot_de_passe, u.mot_de_passe):
        raise HTTPException(401, "E-mail ou mot de passe incorrect.")
    jeton = creer_jeton(db, u)
    db.commit()
    return {"jeton": jeton, "utilisateur": user_json(u)}


@app.post("/auth/deconnexion")
def deconnexion(authorization: str = Header(default=""), db: Session = Depends(get_db)):
    s = db.get(m.Session, empreinte(authorization.removeprefix("Bearer ").strip()))
    if s:
        db.delete(s)
        db.commit()
    return {}


@app.get("/profil")
def lire_profil(uid: int = Depends(utilisateur), db: Session = Depends(get_db)):
    return user_json(db.get(m.User, uid))


@app.put("/profil")
def modifier_profil(d: Profil, uid: int = Depends(utilisateur), db: Session = Depends(get_db)):
    u = db.get(m.User, uid)
    u.nom, u.telephone, u.adresse = d.nom, d.telephone, d.adresse
    db.commit()
    return user_json(u)


# ---------- Catalogue ----------
@app.get("/categories")
def categories(db: Session = Depends(get_db)):
    return [{"id": c.id, "nom": c.nom} for c in db.scalars(select(m.Category).order_by(m.Category.nom))]


@app.get("/caftans")
def liste_caftans(debut: date | None = None, fin: date | None = None, db: Session = Depends(get_db)):
    """Avec debut et fin, seuls les caftans libres sur la période sont renvoyés."""
    liste = db.scalars(select(m.Caftan).where(m.Caftan.archive.is_(False)).order_by(m.Caftan.nom)).all()
    if debut and fin:
        controler_dates(debut, fin)
        liste = [c for c in liste if c.disponible and not chevauchement(db, c.id, debut, fin)]
    return [caftan_json(c) for c in liste]


@app.get("/caftans/{ident}/disponibilite")
def disponibilite(ident: int, debut: date, fin: date, db: Session = Depends(get_db)):
    c = trouver(db, m.Caftan, ident)
    controler_dates(debut, fin)
    jours = (fin - debut).days + 1
    libre = c.disponible and not chevauchement(db, ident, debut, fin)
    return {"disponible": libre, "jours": jours, "prix_total": jours * c.prix_jour}


@app.get("/caftans/{ident}/periodes")
def periodes(ident: int, db: Session = Depends(get_db)):
    q = select(m.Reservation).where(m.Reservation.caftan_id == ident, m.Reservation.statut.in_(ACTIFS),
                                    m.Reservation.date_fin >= date.today()).order_by(m.Reservation.date_debut)
    return [{"date_debut": r.date_debut.isoformat(), "date_fin": r.date_fin.isoformat()}
            for r in db.scalars(q)]


@app.get("/caftans/{ident}/photos")
def photos_caftan(ident: int, db: Session = Depends(get_db)):
    c = trouver(db, m.Caftan, ident)
    return [p.image for p in c.photos] or ([c.photo] if c.photo else [])


# ---------- Réservations ----------
@app.post("/reservations", status_code=201)
def reserver(d: ReservationIn, uid: int = Depends(utilisateur), db: Session = Depends(get_db)):
    controler_dates(d.date_debut, d.date_fin)
    if d.mode_livraison == "DOMICILE" and (len(d.adresse.strip()) < 5 or len(d.telephone.strip()) < 8):
        raise HTTPException(422, "Adresse et téléphone obligatoires pour la livraison.")
    # Verrou sur la ligne du caftan : une seule réservation à la fois pour ce caftan.
    c = db.scalar(select(m.Caftan).where(m.Caftan.id == d.caftan_id).with_for_update())
    if not c or c.archive or not c.disponible:
        raise HTTPException(409, "Ce caftan n'est pas disponible à la location.")
    if chevauchement(db, c.id, d.date_debut, d.date_fin):
        raise HTTPException(409, "Ce caftan est déjà réservé pendant cette période.")
    total = ((d.date_fin - d.date_debut).days + 1) * c.prix_jour
    r = m.Reservation(
        numero="CE-" + uuid.uuid4().hex[:8].upper(), user_id=uid, caftan_id=c.id,
        date_debut=d.date_debut, date_fin=d.date_fin, prix_total=total,
        paiement=m.Payment(mode=d.mode_paiement, montant=total,
                           statut="SIMULE" if d.mode_paiement == "ELECTRONIQUE" else "A_PAYER"),
        livraison=m.Delivery(mode=d.mode_livraison,
                             adresse=d.adresse if d.mode_livraison == "DOMICILE" else "",
                             telephone=d.telephone))
    db.add(r)
    db.commit()
    return reservation_json(r)


@app.get("/reservations/moi")
def mes_reservations(uid: int = Depends(utilisateur), db: Session = Depends(get_db)):
    q = select(m.Reservation).where(m.Reservation.user_id == uid).order_by(m.Reservation.date_debut.desc())
    return [reservation_json(r) for r in db.scalars(q)]


@app.post("/reservations/{ident}/annuler")
def annuler(ident: int, uid: int = Depends(utilisateur), db: Session = Depends(get_db)):
    r = db.get(m.Reservation, ident)
    if not r or r.user_id != uid:
        raise HTTPException(404, "Réservation introuvable.")
    if r.statut != "CONFIRMEE":
        raise HTTPException(409, "Cette réservation ne peut plus être annulée.")
    if debut_reel(r) <= datetime.now():
        raise HTTPException(409, "La location a déjà commencé.")
    r.statut = "ANNULEE" if debut_reel(r) - datetime.now() >= DELAI_ANNULATION else "ANNULATION_DEMANDEE"
    db.commit()
    return reservation_json(r)


# ---------- Administration ----------
@app.post("/admin/categories", status_code=201, dependencies=[Depends(admin)])
def ajouter_categorie(d: CategorieIn, db: Session = Depends(get_db)):
    c = m.Category(nom=d.nom.strip())
    db.add(c)
    try:
        db.commit()
    except IntegrityError:
        raise HTTPException(409, "Cette catégorie existe déjà.")
    return {"id": c.id, "nom": c.nom}


@app.put("/admin/categories/{ident}", dependencies=[Depends(admin)])
def modifier_categorie(ident: int, d: CategorieIn, db: Session = Depends(get_db)):
    c = trouver(db, m.Category, ident)
    c.nom = d.nom.strip()
    try:
        db.commit()
    except IntegrityError:
        raise HTTPException(409, "Cette catégorie existe déjà.")
    return {"id": c.id, "nom": c.nom}


@app.delete("/admin/categories/{ident}", dependencies=[Depends(admin)])
def supprimer_categorie(ident: int, db: Session = Depends(get_db)):
    c = trouver(db, m.Category, ident)
    if db.scalar(select(m.Caftan).where(m.Caftan.categorie_id == ident).limit(1)):
        raise HTTPException(409, "Des caftans (même supprimés, gardés pour l'historique) utilisent cette catégorie.")
    db.delete(c)
    db.commit()
    return {}


@app.post("/admin/caftans", status_code=201, dependencies=[Depends(admin)])
def ajouter_caftan(d: CaftanIn, db: Session = Depends(get_db)):
    trouver(db, m.Category, d.categorie_id)
    c = m.Caftan()
    appliquer(c, d)
    db.add(c)
    db.commit()
    db.refresh(c)
    return caftan_json(c)


@app.put("/admin/caftans/{ident}", dependencies=[Depends(admin)])
def modifier_caftan(ident: int, d: CaftanIn, db: Session = Depends(get_db)):
    c = trouver(db, m.Caftan, ident)
    trouver(db, m.Category, d.categorie_id)
    appliquer(c, d)
    db.commit()
    db.refresh(c)
    return caftan_json(c)


@app.delete("/admin/caftans/{ident}", dependencies=[Depends(admin)])
def supprimer_caftan(ident: int, db: Session = Depends(get_db)):
    c = db.scalar(select(m.Caftan).where(m.Caftan.id == ident).with_for_update())
    if not c or c.archive:
        raise HTTPException(404, "Élément introuvable.")
    if db.scalar(select(m.Reservation).where(m.Reservation.caftan_id == ident,
                 m.Reservation.statut.in_(ACTIFS), m.Reservation.date_fin >= date.today()).limit(1)):
        raise HTTPException(409, "Ce caftan a des réservations en cours ou à venir.")
    if db.scalar(select(m.Reservation.id).where(m.Reservation.caftan_id == ident).limit(1)):
        # Un historique existe : on efface les photos et on retire le caftan partout.
        c.photos, c.photo, c.archive = [], "", True
    else:
        db.delete(c)  # suppression définitive (les photos partent avec)
    db.commit()
    return {}


@app.get("/admin/clientes", dependencies=[Depends(admin)])
def clientes(db: Session = Depends(get_db)):
    q = select(m.User).where(m.User.role == "CLIENTE").order_by(m.User.nom)
    return [user_json(u) for u in db.scalars(q)]


@app.get("/admin/reservations", dependencies=[Depends(admin)])
def toutes_reservations(db: Session = Depends(get_db)):
    q = select(m.Reservation).order_by(m.Reservation.date_debut.desc())
    return [reservation_json(r) for r in db.scalars(q)]


class Decision(BaseModel):
    accepter: bool


@app.post("/admin/reservations/{ident}/decision", dependencies=[Depends(admin)])
def decider(ident: int, d: Decision, db: Session = Depends(get_db)):
    r = db.get(m.Reservation, ident)
    if not r or r.statut != "ANNULATION_DEMANDEE":
        raise HTTPException(409, "Aucune demande d'annulation à traiter.")
    r.statut = "ANNULEE" if d.accepter else "CONFIRMEE"
    db.commit()
    return reservation_json(r)


@app.get("/admin/statistiques", dependencies=[Depends(admin)])
def statistiques(db: Session = Depends(get_db)):
    R = m.Reservation
    compte = lambda q: db.scalar(q) or 0
    top = db.execute(select(m.Caftan.nom, func.count(R.id)).join(R, R.caftan_id == m.Caftan.id)
                     .where(R.statut.in_(ACTIFS)).group_by(m.Caftan.id, m.Caftan.nom)
                     .order_by(func.count(R.id).desc()).limit(5)).all()
    return {
        "caftans": compte(select(func.count(m.Caftan.id)).where(m.Caftan.archive.is_(False))),
        "clientes": compte(select(func.count(m.User.id)).where(m.User.role == "CLIENTE")),
        "reservations": compte(select(func.count(R.id)).where(R.statut.in_(ACTIFS))),
        "demandes": compte(select(func.count(R.id)).where(R.statut == "ANNULATION_DEMANDEE")),
        "en_cours": compte(select(func.count(R.id)).where(R.statut.in_(ACTIFS),
                           R.date_debut <= date.today(), R.date_fin >= date.today())),
        "revenu": int(compte(select(func.sum(R.prix_total)).where(R.statut.in_(ACTIFS)))),
        "top": [{"nom": n, "nombre": k} for n, k in top],
        "dernieres": [reservation_json(r) for r in db.scalars(select(R).order_by(R.id.desc()).limit(3))],
    }
