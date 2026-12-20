# Maquettes Minimalistes & Codes PlantUML Salt — AutoLoc Pro

Ce dossier contient les **maquettes minimalistes en 3 panneaux** (reproduisant le style exact de l'image de référence `STUDENT MANAGEMENT | ADD STUDENT | STUDENT DETAILS`) ainsi que leurs **codes PlantUML Salt (`@startsalt`)** pour l'application **Gestion de Location de Voitures (JavaFX)**.

---

## 1. Planches Visuelles Minimalistes (SVG & Export PNG)

Ouvrez [`index.html`](./index.html) dans votre navigateur pour visualiser toutes les planches, **télécharger les PNG haute résolution** en 1 clic ou **copier le code PlantUML** associé :

| Planche SVG | Panneaux représentés |
|---|---|
| [`01_vehicules_minimal.svg`](./01_vehicules_minimal.svg) | `GESTION VÉHICULES` (Search + case *Disponibles uniquement* + liste + pagination) · `AJOUTER VÉHICULE` (`Save / Cancel`) · `DÉTAILS VÉHICULE` (`Update / Delete`) |
| [`02_clients_minimal.svg`](./02_clients_minimal.svg) | `GESTION CLIENTS` (Search + liste + pagination) · `AJOUTER CLIENT` (CIN, Nom, Téléphone, Permis) · `DÉTAILS CLIENT` (`Update / Delete`) |
| [`03_locations_minimal.svg`](./03_locations_minimal.svg) | `GESTION LOCATIONS` · `CRÉER LOCATION` (avec encadré *Calcul Automatique* et remise `-10 %` > 7 jours) · `DÉTAILS LOCATION` (`Clôturer / Retour`) |
| [`04_accueil_alertes_minimal.svg`](./04_accueil_alertes_minimal.svg) | `ACCUEIL AGENCE` (`SceneManager` + compteurs) · `ERREUR DATES [ERR-04]` (`BusinessException`) · `VÉHICULE DÉJÀ LOUÉ [ERR-06]` |

---

## 2. Codes PlantUML Salt (`plantuml/`)

Ces fichiers s'ouvrent directement avec l'extension **PlantUML** de VS Code (`Alt+D`) ou sur https://www.plantuml.com/plantuml / https://www.planttext.com/ :

| Fichier `.puml` | Syntaxe | Description |
|---|---|---|
| [`plantuml/01_maquette_vehicules.puml`](./plantuml/01_maquette_vehicules.puml) | `@startsalt` | Maquette 3 panneaux de gestion des véhicules avec filtre disponibles. |
| [`plantuml/02_maquette_clients.puml`](./plantuml/02_maquette_clients.puml) | `@startsalt` | Maquette 3 panneaux de gestion des clients. |
| [`plantuml/03_maquette_locations.puml`](./plantuml/03_maquette_locations.puml) | `@startsalt` | Maquette 3 panneaux de création, calcul remise > 7 j et clôture de location. |
| [`plantuml/04_maquette_accueil_et_exceptions.puml`](./plantuml/04_maquette_accueil_et_exceptions.puml) | `@startsalt` | Maquette 3 panneaux de l'accueil et des alertes `BusinessException`. |
| [`plantuml/05_cinematique_salt_globale.puml`](./plantuml/05_cinematique_salt_globale.puml) | `@startuml` + `salt` | Diagramme global combinant les écrans Salt et les flèches de navigation `SceneManager` / `BusinessException`. |
