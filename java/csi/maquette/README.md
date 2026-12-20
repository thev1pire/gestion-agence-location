# Maquettes JavaFX — AutoLoc Pro (8 Interfaces Complètes)

Ce dossier contient le **prototype interactif haute fidélité** (HTML5 / CSS3 / JavaScript, 100 % autonome sans serveur) couvrant **chacune des 8 interfaces** de l'application Desktop JavaFX (**Gestion de Location de Voitures — Agence Locale**).

Toutes les interfaces partagent un état temps réel synchronisé via `localStorage` (`app-state.js`) reproduisant fidèlement les 3 tables (`vehicule`, `client`, `location`), les Services métier et `BusinessException`.

---

## Comment ouvrir les maquettes

1. Double-cliquez sur [`accueil.html`](./accueil.html) (ou [`index.html`](./index.html)) pour l'ouvrir dans Chrome, Edge ou Firefox.
2. Naviguez librement entre les **8 écrans** grâce à la barre supérieure CSI ou au menu latéral JavaFX (`SceneManager`).
3. Cliquez sur **`Mode Capture`** en haut à droite pour masquer la barre de maquette et réaliser des captures d'écran propres pour votre **rapport CSI**.
4. Cliquez sur **`Réinitialiser Démo`** à tout moment pour restaurer les données initiales.

---

## Inventaire des 8 Maquettes Interactives

| # | Fichier | Vue FXML / Classe | Rôle & Interactions Simulées |
|---|---|---|---|
| 01 | [`accueil.html`](./accueil.html) | `home.fxml` (`HomeController`) | **Accueil & Tableau de Bord** : KPIs temps réel, jauge d'occupation du parc (`Disponibles` vs `Loués`), aperçus rapides des véhicules libres et locations en cours. |
| 02 | [`index.html`](./index.html) | `vehicule_view.fxml` (`VehiculeController`) | **Catalogue des Véhicules** : tableau temps réel (`DISPONIBLE` / `LOUÉ`), recherche, filtre catégorie, case **`Disponibles uniquement`**, raccourci `Louer →` et ajout rapide. |
| 03 | [`vehicule-detail.html`](./vehicule-detail.html) | `vehicule_detail_view.fxml` | **Fiche Détails Véhicule** : sélecteur de véhicule, édition (`Update`), suppression protégée (`Delete` — `ERR-11`), historique des contrats et chiffre d'affaires généré par ce véhicule. |
| 04 | [`clients.html`](./clients.html) | `client_view.fxml` (`ClientController`) | **Gestion des Clients** : recherche instantanée (nom, prénom, CIN, téléphone), formulaire CRUD avec unicité CIN / N° de permis (`ERR-10`) et aperçu historique. |
| 05 | [`client-detail.html`](./client-detail.html) | `client_detail_view.fxml` | **Fiche Détails Client** : édition complète (`Update`), suppression protégée (`Delete` — `ERR-12`), cumul financier et tableau complet des contrats du client. |
| 06 | [`locations.html`](./locations.html) | `location_view.fxml` (`LocationController`) | **Création & Suivi des Locations** : simulateur de calcul temps réel (`jours × prix/jour` + **remise auto `-10%` si `> 7 jours`**), boutons de test rapides (`5 j`, `7 j`, `10 j`, `ERR-04`, `ERR-06`), création atomique (`véhicule -> LOUE`) et clôture. |
| 07 | [`location-detail.html`](./location-detail.html) | `location_detail_view.fxml` | **Détails Contrat, Clôture & Bon de Location** : décompte tarifaire figé, bouton de clôture atomique (`véhicule -> DISPONIBLE`), test double clôture (`ERR-07`) et impression du bon. |
| 08 | [`exceptions.html`](./exceptions.html) | `AlertUtil.java` / `BusinessException` | **Centre de Scénarios `BusinessException`** : déclenchement en 1 clic des 8 boîtes d'alerte JavaFX (`ERR-04` à `ERR-12`) pour vos captures de rapport et soutenance. |
