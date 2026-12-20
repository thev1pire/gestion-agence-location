# Architecture du Projet JAVA / JavaFX — Gestion de Location de Voitures (`AutoLoc Pro`)

> Conçue strictement d'après les consignes du document **`projet.pdf`** (EMSI — 4IIR, Mini Projet Programmation JAVA Avancée, Prof. Badr HIRCHOUA) et le cahier des charges **`analyse/gestionLocationVoitures.txt`**.

---

## 1. Principes Architecturaux (MVC en Couches)

L'application applique une **séparation stricte en 5 couches** suivant une démarche ascendante (**bottom-up**) :

```text
  +--------------------+
  |  Vues (FXML / CSS) |  <-- Couche Présentation (Étape 3) : ressources/views/
  +---------+----------+
            ↕
  +---------+----------+
  |    Contrôleurs     |  <-- Couche Contrôle (Étape 3) : controllers/
  +---------+----------+      (Aucun SQL, aucune règle métier — appels Services uniquement)
            ↕
  +---------+----------+
  |      Services      |  <-- Couche Métier (Étape 2) : services/ + services/impl/
  | + BusinessException|      (Dates, remise > 7 j, blocage véhicule loué, transactions)
  +---------+----------+
            ↕
  +---------+----------+
  |     DAO (JDBC)     |  <-- Couche Accès Données (Étape 1) : dao/ + dao/impl/
  +---------+----------+      (PreparedStatement, try-with-resources, zéro règle métier)
            ↕
  +---------+----------+
  |  Base de Données   |  <-- 3 Tables SQL : vehicule, client, location
  +--------------------+
```

### Règles d'Or Obligatoires (conformément à `projet.pdf`)
1. **Sens unique des dépendances** : `Vue <-> Contrôleur <-> Service <-> DAO <-> Base de données`. Un contrôleur **n'appelle jamais directement un DAO**.
2. **Couche DAO pure** :
   - Utiliser **toujours** `PreparedStatement` (jamais de concaténation SQL).
   - Fermer **toutes** les ressources avec `try-with-resources`.
   - **Aucune règle métier** dans les classes DAO (lecture/écriture CRUD uniquement).
   - Tester chaque DAO sans interface graphique avant de passer à l'Étape 2 (`DaoTest`).
3. **Couche Service intelligente** :
   - Une **interface Service** + son **implémentation** (`services/` et `services/impl/`) par entité métier.
   - Le service reçoit ses DAO via leurs **interfaces** (injection par constructeur) afin de rester découplé et testable.
   - Toute violation de règle métier lève une **`BusinessException`** avec un message clair en français.
   - Tester chaque service sans interface graphique avant de passer à l'Étape 3 (`ServiceTest`).
4. **Couche Contrôleur & Vue légère** :
   - Chaque vue `.fxml` (dans `resources/views/`) est associée à un contrôleur Java dans `controllers/`.
   - La navigation multi-scènes est centralisée dans **`utils/SceneManager.java`**.
   - Les contrôleurs capturent les `BusinessException` des services et les affichent proprement via `AlertUtil`.

---

## 2. Arborescence Complète du Projet (`autoloc-javafx/`)

L'arborescence ci-dessous suit exactement la structure finale imposée en pages 4, 6 et 8 de `projet.pdf` :

```text
autoloc-javafx/
├── pom.xml                                      # Configuration Maven (Java 17, JavaFX 21, MySQL JDBC, JUnit 5)
├── sql/
│   └── schema.sql                               # Étape 1.1 : Script SQL des 3 tables (vehicule, client, location) + données démo
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── autoloc/
    │   │           ├── Main.java                # Point d'entrée JavaFX (lance SceneManager -> home.fxml)
    │   │           ├── models/                  # Étape 1.2 : Entités métier (3 tables) + Enums + Devis
    │   │           │   ├── StatutVehicule.java  # Enum : DISPONIBLE, LOUE
    │   │           │   ├── StatutLocation.java  # Enum : EN_COURS, CLOTUREE
    │   │           │   ├── Vehicule.java        # Table `vehicule`
    │   │           │   ├── Client.java          # Table `client`
    │   │           │   ├── Location.java        # Table `location`
    │   │           │   └── DevisLocation.java   # Objet de calcul tarifaire (jours, brut, remise, total)
    │   │           ├── dao/                     # Étape 1.4 : Interfaces DAO générique & spécifiques
    │   │           │   ├── IDao.java            # Interface CRUD générique IDao<T, ID>
    │   │           │   ├── VehiculeDao.java     # Méthodes spécifiques (findByStatut, updateStatut, existsByImmat...)
    │   │           │   ├── ClientDao.java       # Méthodes spécifiques (search, existsByCinOrPermis...)
    │   │           │   ├── LocationDao.java     # Méthodes spécifiques (findByStatut, cloturer, countBy...)
    │   │           │   └── impl/                # Implémentations JDBC (PreparedStatement + try-with-resources)
    │   │           │       ├── VehiculeDaoImpl.java
    │   │           │       ├── ClientDaoImpl.java
    │   │           │       └── LocationDaoImpl.java
    │   │           ├── exceptions/              # Étape 2 : Exceptions métier personnalisées
    │   │           │   └── BusinessException.java
    │   │           ├── services/                # Étape 2.1 : Interfaces de la couche métier
    │   │           │   ├── VehiculeService.java
    │   │           │   ├── ClientService.java
    │   │           │   └── LocationService.java
    │   │           │   └── impl/                # Étape 2.2 : Implémentations des règles métier
    │   │           │       ├── VehiculeServiceImpl.java
    │   │           │       ├── ClientServiceImpl.java
    │   │           │       └── LocationServiceImpl.java
    │   │           ├── controllers/             # Étape 3.2 : Contrôleurs JavaFX (0 SQL, 0 règle métier)
    │   │           │   ├── HomeController.java
    │   │           │   ├── VehiculeController.java
    │   │           │   ├── ClientController.java
    │   │           │   └── LocationController.java
    │   │           └── utils/                   # Classes utilitaires centralisées
    │   │               ├── DBConnection.java    # Étape 1.3 : Connexion JDBC unique (lit db.properties)
    │   │               ├── SceneManager.java    # Étape 3.3 : Gestionnaire centralisé des scènes FXML
    │   │               └── AlertUtil.java       # Affichage standardisé des alertes JavaFX (BusinessException)
    │   └── resources/
    │       ├── db.properties                    # Configuration JDBC (url, user, password)
    │       ├── css/
    │       │   └── styles.css                   # Feuille de style JavaFX
    │       └── views/                           # Étape 3.1 : Vues FXML (éditables dans Scene Builder)
    │           ├── home.fxml                    # Tableau de bord / Accueil + navigation vers les 3 écrans
    │           ├── vehicule_view.fxml           # Écran 1 : Catalogue des véhicules (filtre disponibles)
    │           ├── client_view.fxml             # Écran 2 : Gestion des clients
    │           └── location_view.fxml           # Écran 3 : Création & Clôture de location
    └── test/
        └── java/
            └── com/
                └── autoloc/
                    ├── dao/
                    │   └── DaoTest.java         # Étape 1.5 : Validation couche DAO sans interface graphique
                    └── services/
                        └── ServiceTest.java     # Étape 2.3 : Validation règles métier & BusinessException (JUnit 5)
```

---

## 3. Inventaire des Classes et Responsabilités par Étape (Démarche Bottom-Up)

### Étape 1 — Modèles + Base de Données + Couche DAO
| Package / Fichier | Rôle exact |
|---|---|
| `sql/schema.sql` | Crée les 3 tables (`vehicule`, `client`, `location`) avec PK, FK (`ON DELETE RESTRICT`), `UNIQUE` et `CHECK`. |
| `resources/db.properties` | Externalise `db.url`, `db.user`, `db.password` (aucun identifiant en dur dans le code). |
| `utils/DBConnection.java` | Centralise l'accès à la connexion JDBC (Singleton / fabrique de connexions pour transactions). |
| `models/Vehicule.java` | Modélise un véhicule (`immatriculation`, `marque`, `modele`, `annee`, `categorie`, `carburant`, `prixParJour`, `statut`). |
| `models/Client.java` | Modélise un client (`cin`, `nom`, `prenom`, `telephone`, `email`, `numeroPermis`, `dateInscription`). |
| `models/Location.java` | Modélise un contrat (`vehicule`, `client`, `dateDebut`, `dateFin`, `dateClotureReelle`, `nombreJours`, `prixParJourApplique`, `tauxRemise`, `montantBrut`, `montantRemise`, `montantTotal`, `statut`). |
| `models/DevisLocation.java` | Transporte le résultat du calcul tarifaire temps réel entre `LocationService` et `LocationController`. |
| `dao/IDao.java` | Contrat CRUD générique : `save`, `update`, `deleteById`, `findById`, `findAll`. |
| `dao/*Dao.java` & `dao/impl/*DaoImpl.java` | Requêtes SQL paramétrées (`PreparedStatement`) et mapping `ResultSet` <-> Modèles. |
| `test/.../dao/DaoTest.java` | Vérifie le CRUD complet de chaque DAO avant toute création de service ou d'écran. |

> **Variante Hibernate (optionnelle — page 4 de `projet.pdf`)** : Si vous optez pour Hibernate/JPA à la place de JDBC pur, remplacez `DBConnection.java` + `db.properties` par `HibernateUtil.java` + `hibernate.cfg.xml`, ajoutez `@Entity`, `@Table`, `@Id`, `@ManyToOne` sur `Vehicule`, `Client`, `Location`, et implémentez `dao/impl/*DaoImpl.java` avec `Session` et HQL — **sans rien changer aux couches Services ni Contrôleurs** !

---

### Étape 2 — Couche Service & Logique Métier (`BusinessException`)
| Package / Fichier | Règles métier portées |
|---|---|
| `exceptions/BusinessException.java` | Exception personnalisée portant un `codeErreur` (`ERR-01` à `ERR-12`) et un message clair destiné à l'utilisateur. |
| `services/VehiculeService.java` + `impl/VehiculeServiceImpl.java` | Vérifie champs obligatoires, `prixParJour > 0` (`ERR-09`), unicité immatriculation (`ERR-08`), initialise le statut à `DISPONIBLE`, bloque la suppression d'un véhicule `LOUE` ou lié à des locations (`ERR-11`). |
| `services/ClientService.java` + `impl/ClientServiceImpl.java` | Vérifie champs obligatoires, unicité `cin` et `numeroPermis` (`ERR-10`), bloque la suppression d'un client lié à des locations (`ERR-12`). |
| `services/LocationService.java` + `impl/LocationServiceImpl.java` | **Cœur métier** : (1) contrôle `dateFin > dateDebut` (`ERR-04`), (2) bloque si `vehicule.statut == LOUE` (`ERR-06`), (3) calcule `nombreJours × prixParJour` avec **remise automatique 10 % si `nombreJours > 7`**, (4) exécute création (`EN_COURS` + véhicule `LOUE`) et clôture (`CLOTUREE` + véhicule `DISPONIBLE`) dans une transaction atomique. |
| `test/.../services/ServiceTest.java` | Teste tous les cas valides (5 j, 7 j exacts, 8 j avec remise -10 %, clôture) et tous les rejets `BusinessException`. |

---

### Étape 3 — Vues JavaFX + Contrôleurs + `SceneManager`
| Package / Fichier | Rôle exact |
|---|---|
| `Main.java` | Classe `Application` JavaFX : initialise `SceneManager`, instancie les services et charge `home.fxml`. |
| `utils/SceneManager.java` | Charge les fichiers `/views/*.fxml`, applique `/css/styles.css` et gère les transitions entre scènes (`home`, `vehicule_view`, `client_view`, `location_view`). |
| `utils/AlertUtil.java` | Affiche les boîtes `Alert` JavaFX (succès, avertissement `BusinessException`, confirmation de clôture). |
| `views/home.fxml` + `HomeController.java` | Écran d'accueil / KPIs temps réel (Total véhicules, Disponibles, Loués, Locations en cours, CA) et navigation vers les 3 écrans métier. |
| `views/vehicule_view.fxml` + `VehiculeController.java` | **Écran 1** : `TableView<Vehicule>`, filtre `CheckBox` « Disponibles uniquement », recherche, CRUD véhicules. |
| `views/client_view.fxml` + `ClientController.java` | **Écran 2** : `TableView<Client>`, recherche rapide, CRUD clients. |
| `views/location_view.fxml` + `LocationController.java` | **Écran 3** : Sélection client/véhicule/`DatePicker`, prévisualisation temps réel du devis et de la remise, bouton Créer, tableau des locations + bouton Clôturer. |

---

## 4. Commandes de Démarrage (Maven)

```bash
# 1. Créer la base de données dans MySQL
mysql -u root -p < sql/schema.sql

# 2. Adapter les identifiants dans src/main/resources/db.properties

# 3. Compiler le projet
mvn clean compile

# 4. Exécuter les tests unitaires (Étapes 1.5 et 2.3)
mvn test

# 5. Lancer l'application JavaFX (Étape 3)
mvn javafx:run
```
