# Guide Oral de Soutenance — AutoLoc Pro (10 Diapositives)

Fichier PowerPoint : [`Presentation_AutoLoc_Gestion_Location_Voitures.pptx`](./Presentation_AutoLoc_Gestion_Location_Voitures.pptx) (Format 16:9 Widescreen, 100 % éditable dans PowerPoint).

---

## Structure & Trame Orale (~5 à 7 minutes)

### Slide 01 — Titre & Accroche (~30 s)
- Présenter le thème : **AutoLoc Pro**, une application Desktop JavaFX de gestion de location de voitures pour une agence locale.
- Annoncer immédiatement les **4 axes** de l'exposé : la **Problématique**, la **Solution**, pourquoi elle est **Réalisable**, et en quoi elle est concrètement **Utile**.

### Slide 02 — Fil Conducteur (~20 s)
- Montrer la progression logique : partir d'un vrai problème terrain jusqu'à la preuve de faisabilité technique et de valeur ajoutée au quotidien.

### Slide 03 — AXE 1 : La Problématique (~1 min)
- Expliquer ce qui se passe dans une agence locale gérée sur papier ou Excel :
  1. **Erreurs de prix** : calcul manuel des jours et oubli fréquent des remises au-delà de 7 jours.
  2. **Aucune vue temps réel** : difficile de savoir immédiatement quelles voitures sont libres.
  3. **Double location & erreurs de dates** : risque d'attribuer un véhicule déjà loué ou d'inverser les dates.
  4. **Oubli au retour** : un véhicule rendu mais non remis « Disponible » reste immobilisé et fait perdre du chiffre d'affaires.

### Slide 04 — AXE 2 : La Solution Proposée (Logique Métier) (~1 min)
- Présenter le cœur d'`AutoLoc Pro` (`LocationService` + `BusinessException`) :
  - **Tarification automatisée** : `nombreJours × prixParJour` avec **remise automatique de `-10 %` dès que la durée dépasse 7 jours** (ex. 10 j × 300 DH = 3 000 DH → 2 700 DH).
  - **Statut véhicule piloté automatiquement** : passage à `LOUÉ` à la création (avec blocage `ERR-06` si déjà loué), puis retour automatique à `DISPONIBLE` à la clôture.
  - **Validation stricte** : contrôle `dateFin > dateDebut` (`ERR-04`) et unicité Immatriculation / CIN / Permis.

### Slide 05 — AXE 2 (Suite) : Les 3 Écrans JavaFX (~45 s)
- Présenter visuellement les interfaces construites pour le comptoir :
  - **Catalogue des véhicules** avec son filtre *« Disponibles uniquement »* en 1 clic.
  - **Gestion des clients** (recherche rapide + contrôle CIN / Permis).
  - **Création & Clôture de location** avec simulateur de devis en temps réel et bouton *Clôturer*.

### Slide 06 — AXE 3 : La Solution est-elle Réalisable ? (Technique) (~1 min)
- Répondre franchement : **OUI, à 100 %**, pour trois raisons concrètes :
  1. **Périmètre de données ciblé** : 3 tables relationnelles normalisées (`vehicule`, `client`, `location`) avec clés étrangères et `CHECK`.
  2. **Architecture modulaire en 5 couches** (conforme au cours) : `Vue FXML ↔ Contrôleur ↔ Service ↔ DAO JDBC ↔ MySQL`.
  3. **Stack standard maîtrisée** : Java 17 LTS, JavaFX 21 + Scene Builder, JDBC avec transactions atomiques (`commit`/`rollback`), Maven et JUnit 5.

### Slide 07 — AXE 3 (Suite) : Plan de Réalisation Bottom-Up (~45 s)
- Expliquer la démarche ascendante en **3 étapes** qui élimine le risque d'effet tunnel :
  - **Étape 1** : Base SQL + Modèles + DAO testés sans interface (`DaoTest`).
  - **Étape 2** : Services métier + `BusinessException` validés par 10 tests JUnit 5 (`ServiceTest`).
  - **Étape 3** : Branchement des vues FXML et de `SceneManager` sur un cœur métier déjà fiable.

### Slide 08 — AXE 4 : La Solution est-elle Utile ? (Gains Mesurables) (~45 s)
- Mettre en avant le tableau **Avant / Après** et les 4 chiffres clés :
  - Devis & création de contrat en **moins de 15 secondes** (contre ~5 min manuellement).
  - **0 % d'erreur** sur les tarifs et la remise longue durée.
  - **100 % de protection** contre la double location.
  - Visibilité en **temps réel** sur les véhicules prêts à partir.

### Slide 09 — AXE 4 (Suite) : Utilité par Partie Prenante (~35 s)
- Résumer les bénéfices concrets pour l'**Agent** (zéro calcul mental, alertes guidées), le **Gérant** (taux d'occupation en direct, historique protégé) et le **Client** (rapidité, transparence de la remise `-10 %`).

### Slide 10 — Conclusion & Perspectives (~30 s)
- Conclure sur l'alignement entre besoin réel, faisabilité technique et utilité quotidienne, puis mentionner les évolutions naturelles permises par l'architecture en couches (facture PDF, alertes vidange, pénalités de retard).
