# AutoLocPro — Projet IntelliJ IDEA (Java 17 / JavaFX 21 / Maven)

Application Desktop de **Gestion de Location de Voitures (Agence Locale)** structurée selon l'architecture MVC en 5 couches de [`../instructions/projet.pdf`](../instructions/projet.pdf).

---

## 1. Ouvrir et Lancer dans IntelliJ IDEA (en 3 clics)

1. Dans IntelliJ IDEA : **File → Open...** → sélectionnez le dossier **`d:\projects\java\AutoLocPro`**.
2. Attendez quelques secondes qu'IntelliJ importe automatiquement le `pom.xml` Maven (JDK 17 détecté automatiquement).
3. En haut à droite d'IntelliJ, vous disposez déjà de **3 configurations d'exécution prêtes à l'emploi** (dossier `.run/`) :
   - **`1. Lancer AutoLocPro (JavaFX)`** → Lance directement l'application Desktop (`com.autoloc.Launcher`) sans avoir à configurer `--module-path` !
   - **`2. Tester Couche DAO (Étape 1.5)`** → Teste le CRUD JDBC en console (`DaoTest`).
   - **`3. Tests Unitaires Services JUnit 5 (Étape 2.3)`** → Exécute les **10 tests unitaires JUnit 5** (`ServiceTest`).

---

## 2. Base de Données (Zéro-Config SQLite ou Serveur MySQL 8)

Le fichier [`src/main/resources/db.properties`](./src/main/resources/db.properties) propose deux modes :

- **Mode A (Actif par défaut — Zéro serveur)** : utilise `jdbc:sqlite:autoloc.db`. Au premier clic sur **Run ▶**, `DatabaseInitializer` crée automatiquement les **3 tables** (`vehicule`, `client`, `location`) et pré-remplit 6 véhicules, 4 clients et 2 locations en cours.
- **Mode B (Serveur MySQL 8 / XAMPP / WAMP)** : décommentez la ligne `jdbc:mysql://localhost:3306/autoloc_db?...` dans `db.properties` (ou exécutez [`sql/schema_mysql.sql`](./sql/schema_mysql.sql)). La base, les 3 tables et les données de démo se créent automatiquement.

---

## 3. Ouvrir les Vues dans Scene Builder

Faites un clic droit dans IntelliJ sur n'importe quel fichier de [`src/main/resources/views/`](./src/main/resources/views/) (`home.fxml`, `vehicule_view.fxml`, `client_view.fxml`, `location_view.fxml`) → **Open In SceneBuilder**.
