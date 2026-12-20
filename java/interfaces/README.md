# Interfaces Wireframes — Gestion de Location de Voitures (JavaFX)

Ce dossier contient les **5 planches d'interfaces wireframe** (style épuré en 3 panneaux, identique au modèle de `projet.pdf` page 9) conçues pour :
1. Illustrer directement votre **rapport CSI** (exportables en PNG haute résolution 2× depuis [`index.html`](./index.html) ou insérables directement en SVG dans Word/PowerPoint).
2. Servir de référence visuelle avant la création des écrans FXML dans **Scene Builder** (Étape 3.1 de `projet.pdf`).

## Inventaire des Planches

| Fichier | Vue FXML associée | Contenu des 3 Panneaux |
|---|---|---|
| [`01_accueil_navigation.svg`](./01_accueil_navigation.svg) | `home.fxml` | Accueil & menu `SceneManager` (+ KPIs temps réel) · Aperçu Véhicules disponibles · Aperçu Locations en cours |
| [`02_gestion_vehicules.svg`](./02_gestion_vehicules.svg) | `vehicule_view.fxml` | Catalogue Véhicules (recherche + case *Disponibles uniquement* + pagination) · Ajouter Véhicule · Détails Véhicule (Update / Delete) |
| [`03_gestion_clients.svg`](./03_gestion_clients.svg) | `client_view.fxml` | Gestion Clients (recherche + liste paginée) · Ajouter Client (CIN, Permis) · Détails Client (Update / Delete) |
| [`04_gestion_locations.svg`](./04_gestion_locations.svg) | `location_view.fxml` | Suivi des Locations · Créer une Location (dates + encadré calcul auto & remise `-10 %` si `> 7 j`) · Détails & Clôture (`DISPONIBLE` auto) |
| [`05_alertes_business_exception.svg`](./05_alertes_business_exception.svg) | `AlertUtil.java` | Alerte `ERR-04` (`dateFin > dateDebut`) · Alerte `ERR-06` (véhicule déjà loué) · Dialogue de confirmation de clôture |

## Visualisation & Export PNG

Double-cliquez sur [`index.html`](./index.html) pour afficher les 5 planches ensemble et cliquez sur **`Télécharger PNG`** sur chaque planche pour obtenir une image nette prête pour votre rapport.
