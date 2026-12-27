"""Tests : lancer un serveur puis `pytest -q` (URL modifiable avec API_URL)."""
import os
import uuid
from concurrent.futures import ThreadPoolExecutor
from datetime import date, timedelta

import httpx

URL = os.getenv("API_URL", "http://127.0.0.1:8000")


def jour(n):
    return (date.today() + timedelta(days=n)).isoformat()


def client(jeton=None):
    return httpx.Client(base_url=URL, timeout=60,
                        headers={"Authorization": f"Bearer {jeton}"} if jeton else {})


def nouvelle_cliente():
    r = client().post("/auth/inscription", json={"nom": "Test", "email": f"{uuid.uuid4().hex}@t.ma",
                      "telephone": "0612345678", "mot_de_passe": "motdepasse1"})
    assert r.status_code == 201, r.text
    return client(r.json()["jeton"])


def admin():
    r = client().post("/auth/connexion", json={"email": "admin@caftan.ma", "mot_de_passe": "Admin1234"})
    return client(r.json()["jeton"])


def nouveau_caftan(a):
    cat = a.get("/categories").json()[0]["id"]
    r = a.post("/admin/caftans", json={"nom": "Essai", "categorie_id": cat, "couleur": "Rose",
                                       "taille": "M", "prix_jour": 100})
    assert r.status_code == 201, r.text
    return r.json()["id"]


def demande(cid, debut, fin, **extra):
    return {"caftan_id": cid, "date_debut": jour(debut), "date_fin": jour(fin),
            "mode_paiement": "BOUTIQUE", "mode_livraison": "RETRAIT", **extra}


def test_reservation_prix_et_chevauchement():
    cid = nouveau_caftan(admin())
    c = nouvelle_cliente()
    r = c.post("/reservations", json=demande(cid, 10, 12))
    assert r.status_code == 201 and r.json()["prix_total"] == 300
    for debut, fin in [(12, 14), (8, 10), (11, 11), (9, 13)]:
        assert c.post("/reservations", json=demande(cid, debut, fin)).status_code == 409
    assert c.post("/reservations", json=demande(cid, 13, 14)).status_code == 201


def test_demandes_simultanees():
    a = admin()
    for _ in range(5):
        cid = nouveau_caftan(a)
        clientes = [nouvelle_cliente() for _ in range(8)]
        with ThreadPoolExecutor(8) as ex:
            codes = list(ex.map(lambda c: c.post("/reservations", json=demande(cid, 20, 22)).status_code,
                                clientes))
        assert sorted(codes) == [201] + [409] * 7, codes


def test_annulation_48h():
    a = admin()
    c = nouvelle_cliente()
    loin = c.post("/reservations", json=demande(nouveau_caftan(a), 10, 11)).json()
    assert c.post(f"/reservations/{loin['id']}/annuler").json()["statut"] == "ANNULEE"
    proche = c.post("/reservations", json=demande(nouveau_caftan(a), 1, 2)).json()
    assert c.post(f"/reservations/{proche['id']}/annuler").json()["statut"] == "ANNULATION_DEMANDEE"
    r = a.post(f"/admin/reservations/{proche['id']}/decision", json={"accepter": False})
    assert r.json()["statut"] == "CONFIRMEE"


def test_securite_et_validation():
    c = nouvelle_cliente()
    cid = nouveau_caftan(admin())
    assert client().post("/reservations", json=demande(cid, 5, 6)).status_code == 401
    assert c.get("/admin/clientes").status_code == 403
    assert c.post("/reservations", json=demande(cid, -2, 3)).status_code == 422
    assert c.post("/reservations", json=demande(cid, 6, 5)).status_code == 422
    assert c.post("/reservations", json=demande(cid, 5, 6, mode_livraison="DOMICILE")).status_code == 422
    autre = nouvelle_cliente()
    r = c.post("/reservations", json=demande(cid, 5, 6)).json()
    assert autre.post(f"/reservations/{r['id']}/annuler").status_code == 404
    assert admin().delete(f"/admin/caftans/{cid}").status_code == 409
    assert admin().get("/admin/statistiques").status_code == 200


def test_photos_et_suppression():
    a = admin()
    cat = a.get("/categories").json()[0]["id"]
    corps = {"nom": "Photos", "categorie_id": cat, "couleur": "Rose", "taille": "M", "prix_jour": 100,
             "photos": ["QUFB", "QkJC", "Q0ND"]}
    c = a.post("/admin/caftans", json=corps).json()
    assert c["photo"] == "QUFB"
    assert client().get(f"/caftans/{c['id']}/photos").json() == ["QUFB", "QkJC", "Q0ND"]
    # sans "photos", on garde les photos existantes
    sans = {k: v for k, v in corps.items() if k != "photos"}
    assert a.put(f"/admin/caftans/{c['id']}", json=sans).json()["photo"] == "QUFB"
    r = a.put(f"/admin/caftans/{c['id']}", json={**corps, "photos": ["Q0ND"]})
    assert r.json()["photo"] == "Q0ND"
    assert client().get(f"/caftans/{c['id']}/photos").json() == ["Q0ND"]
    assert a.post("/admin/caftans", json={**corps, "photos": ["QUFB"] * 7}).status_code == 422
    assert a.delete(f"/admin/caftans/{c['id']}").status_code == 200
    assert client().get(f"/caftans/{c['id']}/photos").status_code == 404
    assert "dernieres" in a.get("/admin/statistiques").json()
