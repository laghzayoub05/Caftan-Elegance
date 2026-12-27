"""Ajoute les caftans d'exemple avec leurs photos : python ajouter_demo.py
Peut être relancé : un caftan qui a déjà des photos n'est pas modifié."""
import base64
from pathlib import Path

from sqlalchemy import select

import models as m
from database import SessionLocal
from main import initialiser

DOSSIER = Path(__file__).parent / "photos_demo"

# nom, catégorie, couleur, taille, prix, photos, description
EXEMPLES = [
    ("Caftan Royal", "Mariage", "Bordeaux", "M", 350, ["royal"],
     "Caftan bordeaux orné d'une large broderie dorée sur le devant et les manches, avec ceinture assortie."),
    ("Caftan Nuit d'Or", "Soirée", "Bordeaux", "M", 500, ["nuit_or_1", "nuit_or_2"],
     "Caftan de soirée aux motifs scintillants dorés, ouverture bordeaux et ceinture avec boucle."),
    ("Caftan Reine", "Mariage", "Bordeaux", "L", 600, ["reine"],
     "Ensemble en velours bordeaux richement brodé d'or, idéal pour la mariée."),
    ("Caftan Saphir", "Fête", "Bleu", "S", 300, ["saphir"],
     "Caftan bleu roi léger avec broderie argentée et ceinture claire."),
    ("Caftan Élégance", "Fête", "Bleu", "L", 450, ["elegance"],
     "Caftan bleu nuit aux finitions ton sur ton et ceinture à boucle."),
    ("Caftan Émeraude", "Soirée", "Vert", "S", 400, ["emeraude"],
     "Caftan vert émeraude à broderies dorées, avec jupe intérieure crème."),
    ("Caftan Jade", "Soirée", "Vert", "M", 420, ["jade"],
     "Caftan vert foncé avec broderie claire et ceinture assortie."),
]


def lire(nom):
    return base64.b64encode((DOSSIER / f"{nom}.jpg").read_bytes()).decode()


def ajouter():
    initialiser()
    with SessionLocal.begin() as db:
        for nom, categorie, couleur, taille, prix, photos, description in EXEMPLES:
            c = db.scalar(select(m.Caftan).where(m.Caftan.nom == nom, m.Caftan.archive.is_(False)))
            if c and c.photo:
                print("Déjà prêt :", nom)
                continue
            if not c:
                cat = db.scalar(select(m.Category).where(m.Category.nom == categorie))
                if not cat:
                    cat = m.Category(nom=categorie)
                    db.add(cat)
                c = m.Caftan(nom=nom, categorie=cat, couleur=couleur, taille=taille, prix_jour=prix)
                db.add(c)
            c.description = description
            images = [lire(p) for p in photos]
            c.photo = images[0]
            c.photos = [m.Photo(position=i, image=img) for i, img in enumerate(images)]
            print("Ajouté :", nom)


if __name__ == "__main__":
    ajouter()
