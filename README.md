# Caftan Élégance
### Application mobile Android de location de caftans marocains

<p align="center">
  <strong>L'élégance marocaine à chaque instant.</strong>
</p>

---

## 1. Présentation du projet

**Caftan Élégance** est une application mobile Android dédiée à la location de caftans marocains.

L'application permet aux clientes de découvrir une collection de caftans, consulter leurs caractéristiques, visualiser leurs photos et gérer leurs réservations.

Elle intègre également un espace administrateur permettant de gérer les caftans, les clientes et les réservations à travers une interface dédiée.

Le projet repose sur une architecture Client-Serveur composée d'une application Android, d'une API REST et d'une base de données.

## 2. Objectifs du projet

- Digitaliser le processus de location de caftans.
- Faciliter la recherche et la consultation des caftans.
- Simplifier la gestion des réservations.
- Centraliser les informations des clientes.
- Permettre à l'administrateur de gérer le catalogue.
- Proposer une interface simple, intuitive et élégante.
- Assurer la communication entre l'application mobile et le serveur.

## 3. Fonctionnalités principales

### 3.1 Espace client

- Création d'un compte.
- Authentification et connexion.
- Consultation du catalogue des caftans.
- Affichage des photos et des caractéristiques.
- Consultation des prix de location.
- Consultation et gestion des réservations.
- Consultation de l'historique des réservations.
- Demande d'annulation d'une réservation.

### 3.2 Espace administrateur

- Tableau de bord avec statistiques.
- Consultation du nombre de caftans et de clientes.
- Gestion des caftans : ajout, modification et gestion des photos.
- Gestion des clientes.
- Consultation des réservations.
- Gestion des demandes d'annulation.
- Suivi des réservations et des activités.
- Consultation des statistiques de l'activité.

## 4. Captures d'écran de l'application

### 4.1 Interface d'accueil

![Accueil client](docs/images/home-client.png)

### 4.2 Authentification

![Page de connexion](docs/images/login.png)

### 4.3 Catalogue des caftans

![Catalogue des caftans](docs/images/caftans.png)

### 4.4 Espace administrateur

**Tableau de bord**

![Dashboard administrateur](docs/images/admin-dashboard.png)

**Gestion des caftans**

![Gestion des caftans](docs/images/caftans.png)

**Modification d'un caftan**

![Modification d'un caftan](docs/images/edit-caftan.png)

**Gestion des clientes**

![Gestion des clientes](docs/images/clients.png)

**Gestion des réservations**

![Réservations administrateur](docs/images/reservations.png)

### 4.5 Réservations côté client

![Mes réservations](docs/images/my-reservations.png)

## 5. Architecture technique

Le projet utilise une architecture Client-Serveur organisée en trois parties principales.

### Application mobile Android

- Affichage des interfaces utilisateur.
- Gestion des interactions avec les clientes et l'administrateur.
- Communication avec le Backend à travers des requêtes HTTP.
- Affichage des informations reçues depuis l'API.

### Backend

- API REST développée avec FastAPI.
- Gestion de l'authentification.
- Gestion des caftans.
- Gestion des clientes.
- Gestion des réservations.
- Traitement des demandes d'annulation.

### Base de données

- SQLite comme base de données locale par défaut du Backend.
- Possibilité de configurer MySQL.
- SQLAlchemy pour la gestion des opérations sur la base de données.

## 6. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java | Développement Android |
| XML | Conception des interfaces |
| Android Studio | Environnement de développement |
| Python | Développement Backend |
| FastAPI | Création de l'API REST |
| SQLAlchemy | Gestion des données |
| SQLite | Base de données par défaut |
| MySQL | Alternative de base de données |
| Git | Gestion des versions |
| GitHub | Hébergement du code source |

## 7. Structure du projet

```text
Caftan-Elegance/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           ├── res/
│           └── AndroidManifest.xml
│
├── backend/
│   ├── main.py
│   ├── models.py
│   ├── database.py
│   ├── securite.py
│   ├── requirements.txt
│   ├── schema_mysql.sql
│   ├── test_api.py
│   └── photos_demo/
│
├── docs/
│   ├── images/
│   │   ├── home-client.png
│   │   ├── login.png
│   │   ├── admin-dashboard.png
│   │   ├── caftans.png
│   │   ├── clients.png
│   │   ├── edit-caftan.png
│   │   ├── reservations.png
│   │   └── my-reservations.png
│   │
│   ├── cas_utilisation.png
│   └── modele_base.png
│
├── gradle/
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── README.md
└── GUIDE.docx
```

## 8. Installation et configuration

### 8.1 Prérequis

- Android Studio.
- JDK compatible avec le projet.
- Python 3.
- pip.
- Un appareil Android ou un émulateur.

### 8.2 Configuration du Backend

Accéder au dossier Backend :

```bash
cd backend
```

Créer un environnement virtuel :

```bash
python -m venv .venv
```

Activer l'environnement virtuel sous Windows :

```powershell
.\.venv\Scripts\Activate.ps1
```

Installer les dépendances :

```bash
pip install -r requirements.txt
```

Démarrer le serveur :

```bash
python -m uvicorn main:app --host 0.0.0.0 --port 8000
```

### 8.3 Documentation de l'API

Une fois le serveur démarré, la documentation interactive de l'API est accessible à l'adresse :

```text
http://127.0.0.1:8000/docs
```

### 8.4 Configuration de l'application Android

1. Ouvrir le projet dans Android Studio.
2. Synchroniser le projet avec Gradle.
3. Configurer l'adresse du Backend selon l'environnement utilisé.
4. Démarrer un émulateur ou connecter un appareil Android.
5. Exécuter l'application.

Pour un appareil Android connecté au même réseau Wi-Fi que le PC hébergeant le Backend, utiliser l'adresse IP locale du PC suivie du port `8000`.

## 9. Compte administrateur de démonstration

Un compte administrateur de démonstration est disponible pour accéder à l'espace d'administration et tester les fonctionnalités.

| Champ | Informations |
|---|---|
| Email | admin@caftan.ma |
| Mot de passe | Admin1234 |
| Rôle | Administrateur |

Ces identifiants sont destinés à la démonstration académique du projet.

## 10. Architecture et conception

Le dossier `docs/` contient les documents et diagrammes de conception du projet.

### Diagramme de cas d'utilisation

![Diagramme de cas d'utilisation](docs/cas_utilisation.png)

### Modèle de la base de données

![Modèle de la base de données](docs/modele_base.png)

## 11. Perspectives d'amélioration

- Intégration d'une solution de paiement en ligne.
- Déploiement du Backend sur un serveur distant.
- Amélioration de la synchronisation des données.
- Ajout de notifications pour les réservations.
- Amélioration de la gestion des disponibilités.
- Optimisation de l'expérience utilisateur.

## 12. Auteur

**Projet académique : Caftan Élégance**

Développement d'une application mobile Android de location de caftans marocains avec une API REST et une base de données.

---

<p align="center">
  <strong>Caftan Élégance</strong><br>
  L'élégance marocaine à chaque instant.
</p>