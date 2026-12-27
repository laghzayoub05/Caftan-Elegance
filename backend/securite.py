"""Hachage des mots de passe (PBKDF2) et jetons de connexion."""
import hashlib
import hmac
import secrets
from datetime import datetime, timedelta

from fastapi import Depends, Header, HTTPException

import models
from database import SessionLocal

ITERATIONS = 200_000


def hacher(mot_de_passe: str) -> str:
    sel = secrets.token_bytes(16)
    h = hashlib.pbkdf2_hmac("sha256", mot_de_passe.encode(), sel, ITERATIONS)
    return f"{sel.hex()}${h.hex()}"


def verifier(mot_de_passe: str, stocke: str) -> bool:
    sel, attendu = stocke.split("$")
    h = hashlib.pbkdf2_hmac("sha256", mot_de_passe.encode(), bytes.fromhex(sel), ITERATIONS)
    return hmac.compare_digest(h.hex(), attendu)


def empreinte(jeton: str) -> str:
    return hashlib.sha256(jeton.encode()).hexdigest()


def creer_jeton(db, user) -> str:
    jeton = secrets.token_urlsafe(32)
    db.add(models.Session(jeton=empreinte(jeton), user_id=user.id,
                          expire_le=datetime.now() + timedelta(days=7)))
    return jeton


def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()


def utilisateur(authorization: str = Header(default="")) -> int:
    """Renvoie l'id de l'utilisateur connecté, sinon 401.
    Session séparée et fermée tout de suite : elle ne garde aucun verrou."""
    with SessionLocal() as db:
        s = db.get(models.Session, empreinte(authorization.removeprefix("Bearer ").strip()))
        if not s or s.expire_le < datetime.now():
            raise HTTPException(401, "Veuillez vous reconnecter.")
        return s.user_id


def admin(user_id: int = Depends(utilisateur)) -> int:
    with SessionLocal() as db:
        if db.get(models.User, user_id).role != "ADMIN":
            raise HTTPException(403, "Accès réservé à l'administrateur.")
    return user_id
