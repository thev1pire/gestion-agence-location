# Dossier UML — Gestion de Location de Voitures (Agence Locale | Java / JavaFX)

Ce dossier regroupe l'ensemble des **17 diagrammes UML 2.x** couvrant l'analyse fonctionnelle, la conception orientée objet (3 tables + `Service` + `BusinessException`), les scénarios dynamiques, les écrans JavaFX et l'architecture logicielle/matérielle du projet.

---

## Inventaire des Diagrammes

### 1. Cas d'Utilisation (`01_cas_utilisation/`)
| Fichier | Description |
|---|---|
| `01_use_case_global.puml` | Vue globale des acteurs (`Agent d'Agence`, `Client` au comptoir) et des 19 cas d'utilisation répartis en 3 packages (`Parc Automobile`, `Clients`, `Locations & Tarification`) avec `<<include>>` / `<<extend>>`. |
| `02_use_case_location_detail.puml` | Zoom détaillé sur la création/clôture de location, le calcul avec remise (> 7 jours) et la levée de `BusinessException`. |

### 2. Classes, Données & Packages (`02_classes_et_donnees/`)
| Fichier | Description |
|---|---|
| `01_diagramme_classes.puml` | Diagramme de classes complet : 3 entités (`Vehicule`, `Client`, `Location`), DTO `DevisLocation`, 2 enums (`StatutVehicule`, `StatutLocation`), `BusinessException` et les 3 services métier. |
| `02_modele_relationnel_mld.puml` | Modèle Logique de Données (MLD / ERD) strictement sur les **3 tables** (`VEHICULE`, `CLIENT`, `LOCATION`) avec PK, FK (`ON DELETE RESTRICT`), contraintes `UNIQUE` et `CHECK`. |
| `03_diagramme_packages.puml` | Découpage en packages Java / Maven (`fxml`, `css`, `controller`, `service`, `exception`, `dao`, `dao.impl`, `model`, `util`). |

### 3. Diagrammes de Séquence (`03_sequences/`)
| Fichier | Description |
|---|---|
| `01_seq_creation_location.puml` | Scénario critique complet : aperçu devis temps réel, contrôle `dateFin > dateDebut`, blocage véhicule déjà `LOUE` (`BusinessException`), calcul remise 10 % (> 7 j) et transaction SQL atomique (`INSERT location` + `UPDATE vehicule`). |
| `02_seq_cloture_location.puml` | Clôture d'une location `EN_COURS` : confirmation agent, vérification statut (`BusinessException` si déjà clôturée), transaction SQL atomique (`CLOTUREE` + retour véhicule à `DISPONIBLE`). |
| `03_seq_gestion_catalogue_vehicules.puml` | Catalogue des véhicules : chargement, filtre « Disponibles uniquement » (`FilteredList`), ajout (contrôle unicité immatriculation et `prixParJour > 0`) et suppression protégée. |
| `04_seq_gestion_clients.puml` | Gestion des clients : ajout avec vérification unicité CIN/N° permis et suppression protégée si lié à des locations (`BusinessException`). |

### 4. Activités & États-Transitions (`04_activites_et_etats/`)
| Fichier | Description |
|---|---|
| `01_activite_creation_location.puml` | Workflow de création d'une location avec couloirs d'activité (*swimlanes* : Agent, JavaFX, `LocationService`, DAO/SQL), branche remise > 7 jours et gestion `BusinessException`. |
| `02_activite_cloture_et_suivi_parc.puml` | Workflow de suivi temps réel du parc (filtre disponibles) et de clôture d'une location au retour du véhicule. |
| `03_etats_vehicule.puml` | Machine à états de `Vehicule` (`DISPONIBLE` ↔ `LOUE`) avec gardes de blocage et de suppression. |
| `04_etats_location.puml` | Machine à états de `Location` (`EN_COURS` → `CLOTUREE`) avec actions automatiques sur le statut du véhicule. |

### 5. Composants & Déploiement (`05_architecture_composants_deploiement/`)
| Fichier | Description |
|---|---|
| `01_diagramme_composants.puml` | Architecture des composants JavaFX, Services Métier (`BusinessException`), DAO JDBC, Base SQL (3 tables) et suite de tests JUnit 5. |
| `02_diagramme_deploiement.puml` | Topologie de déploiement sur le poste de l'agence : JVM + JavaFX + Driver JDBC en mode autonome SQLite ou multi-postes LAN avec MySQL 8. |

### 6. Interfaces & Navigation (`06_interfaces_et_navigation/`)
| Fichier | Description |
|---|---|
| `01_diagramme_navigation_interfaces.puml` | Cinématique complète des 3 écrans JavaFX (`Catalogue Véhicules`, `Gestion Clients`, `Création/Clôture Location`) au sein du `BorderPane` principal et des modales `BusinessException`. |
| `02_contrats_interfaces_java.puml` | Contrats UML des interfaces DAO (`VehiculeDAO`, `ClientDAO`, `LocationDAO`), des services (`VehiculeService`, `ClientService`, `LocationService`) et de `BusinessException`. |

---

## Comment visualiser et exporter les diagrammes (PNG / SVG)

1. **Aperçu instantané sans extension** : ouvrez [`APERCU_MERMAID.md`](./APERCU_MERMAID.md) dans VS Code / Antigravity (`Ctrl+Shift+V`).
2. **Dans VS Code (PlantUML)** : installez l'extension **PlantUML** (`jebbs.plantuml`), ouvrez n'importe quel fichier `.puml` et appuyez sur `Alt+D`, puis clic droit → *Export Current Diagram* (PNG / SVG).
3. **En ligne (sans installation)** : copiez le contenu d'un fichier `.puml` sur https://www.plantuml.com/plantuml ou https://www.planttext.com/ et téléchargez l'image en PNG/SVG haute résolution pour votre rapport.
