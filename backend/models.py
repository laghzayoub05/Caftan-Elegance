"""Les six tables du cahier des charges, plus Sessions pour les jetons de connexion."""
from sqlalchemy import Boolean, Column, Date, DateTime, ForeignKey, Integer, String, Text, func
from sqlalchemy.dialects.mysql import LONGTEXT
from sqlalchemy.orm import relationship
from database import Base


class User(Base):
    __tablename__ = "users"
    id = Column(Integer, primary_key=True)
    nom = Column(String(100), nullable=False)
    email = Column(String(150), nullable=False, unique=True)
    telephone = Column(String(30), nullable=False)
    adresse = Column(String(255), nullable=False, default="")
    mot_de_passe = Column(String(200), nullable=False)  # haché, jamais en clair
    role = Column(String(10), nullable=False, default="CLIENTE")


class Session(Base):
    __tablename__ = "sessions"
    jeton = Column(String(64), primary_key=True)  # empreinte SHA-256 du jeton
    user_id = Column(Integer, ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    expire_le = Column(DateTime, nullable=False)


class Category(Base):
    __tablename__ = "categories"
    id = Column(Integer, primary_key=True)
    nom = Column(String(80), nullable=False, unique=True)


class Caftan(Base):
    __tablename__ = "caftans"
    id = Column(Integer, primary_key=True)
    nom = Column(String(120), nullable=False)
    description = Column(Text, nullable=False, default="")
    categorie_id = Column(Integer, ForeignKey("categories.id"), nullable=False)
    couleur = Column(String(50), nullable=False)
    taille = Column(String(10), nullable=False)
    prix_jour = Column(Integer, nullable=False)  # en dirhams
    photo = Column(Text().with_variant(LONGTEXT, "mysql"), nullable=False, default="")  # JPEG base64
    disponible = Column(Boolean, nullable=False, default=True)
    archive = Column(Boolean, nullable=False, default=False)  # supprimé mais gardé pour l'historique
    categorie = relationship("Category")
    photos = relationship("Photo", cascade="all, delete-orphan", order_by="Photo.position")


class Photo(Base):
    """Toutes les photos d'un caftan ; la première est aussi copiée dans Caftan.photo."""
    __tablename__ = "photos"
    id = Column(Integer, primary_key=True)
    caftan_id = Column(Integer, ForeignKey("caftans.id", ondelete="CASCADE"), nullable=False, index=True)
    position = Column(Integer, nullable=False)
    image = Column(Text().with_variant(LONGTEXT, "mysql"), nullable=False)


class Reservation(Base):
    __tablename__ = "reservations"
    id = Column(Integer, primary_key=True)
    numero = Column(String(20), nullable=False, unique=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    caftan_id = Column(Integer, ForeignKey("caftans.id"), nullable=False, index=True)
    date_debut = Column(Date, nullable=False)
    date_fin = Column(Date, nullable=False)
    prix_total = Column(Integer, nullable=False)
    statut = Column(String(25), nullable=False, default="CONFIRMEE")
    creee_le = Column(DateTime, server_default=func.now())
    user = relationship("User")
    caftan = relationship("Caftan")
    paiement = relationship("Payment", uselist=False, cascade="all, delete-orphan")
    livraison = relationship("Delivery", uselist=False, cascade="all, delete-orphan")


class Payment(Base):
    __tablename__ = "payments"
    id = Column(Integer, primary_key=True)
    reservation_id = Column(Integer, ForeignKey("reservations.id"), nullable=False, unique=True)
    mode = Column(String(15), nullable=False)    # BOUTIQUE ou ELECTRONIQUE
    statut = Column(String(15), nullable=False)  # A_PAYER ou SIMULE
    montant = Column(Integer, nullable=False)


class Delivery(Base):
    __tablename__ = "deliveries"
    id = Column(Integer, primary_key=True)
    reservation_id = Column(Integer, ForeignKey("reservations.id"), nullable=False, unique=True)
    mode = Column(String(10), nullable=False)  # RETRAIT ou DOMICILE
    adresse = Column(String(255), nullable=False, default="")
    telephone = Column(String(30), nullable=False, default="")
