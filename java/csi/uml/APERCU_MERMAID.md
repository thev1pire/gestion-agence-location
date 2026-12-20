# Aperçu Rapide des Diagrammes UML (Mermaid) — Gestion de Location de Voitures

> Ouvrez ce fichier en mode **Aperçu Markdown** (`Ctrl+Shift+V`) pour visualiser immédiatement les diagrammes principaux sans installer PlantUML. Les versions UML 2.x complètes prêtes pour l'export rapport sont dans les fichiers `.puml` des sous-dossiers.

---

## 1. Diagramme de Classes (3 Entités + Services + BusinessException)

```mermaid
classDiagram
    class StatutVehicule {
        <<enumeration>>
        DISPONIBLE
        LOUE
    }

    class StatutLocation {
        <<enumeration>>
        EN_COURS
        CLOTUREE
    }

    class Vehicule {
        -Long id
        -String immatriculation
        -String marque
        -String modele
        -int annee
        -String categorie
        -String carburant
        -BigDecimal prixParJour
        -StatutVehicule statut
        +estDisponible() boolean
    }

    class Client {
        -Long id
        -String cin
        -String nom
        -String prenom
        -String telephone
        -String email
        -String numeroPermis
        -LocalDate dateInscription
        +getNomComplet() String
    }

    class Location {
        -Long id
        -LocalDate dateDebut
        -LocalDate dateFin
        -LocalDate dateClotureReelle
        -long nombreJours
        -BigDecimal prixParJourApplique
        -BigDecimal tauxRemise
        -BigDecimal montantBrut
        -BigDecimal montantRemise
        -BigDecimal montantTotal
        -StatutLocation statut
        +estEnCours() boolean
    }

    class BusinessException {
        <<Exception>>
        -String codeErreur
        +getCodeErreur() String
    }

    class LocationService {
        +int SEUIL_REMISE_JOURS = 7
        +BigDecimal TAUX_REMISE = 0.10
        +calculerDevis(v, debut, fin) DevisLocation
        +creerLocation(clientId, vehiculeId, debut, fin) Location
        +cloturerLocation(locationId) Location
    }

    Client "1" --> "0..*" Location : effectue
    Vehicule "1" --> "0..*" Location : concerne
    Vehicule --> StatutVehicule
    Location --> StatutLocation
    LocationService ..> Location : crée / clôture
    LocationService ..> Vehicule : MAJ statut
    LocationService ..> BusinessException : throws
```

---

## 2. Modèle Logique de Données — MLD (3 Tables)

```mermaid
erDiagram
    VEHICULE {
        BIGINT id PK
        VARCHAR immatriculation UK
        VARCHAR marque
        VARCHAR modele
        INT annee
        VARCHAR categorie
        VARCHAR carburant
        DECIMAL prix_par_jour
        VARCHAR statut
    }

    CLIENT {
        BIGINT id PK
        VARCHAR cin UK
        VARCHAR nom
        VARCHAR prenom
        VARCHAR telephone
        VARCHAR email
        VARCHAR numero_permis UK
        DATE date_inscription
    }

    LOCATION {
        BIGINT id PK
        BIGINT vehicule_id FK
        BIGINT client_id FK
        DATE date_debut
        DATE date_fin
        DATE date_cloture_reelle
        INT nombre_jours
        DECIMAL prix_par_jour_applique
        DECIMAL taux_remise
        DECIMAL montant_brut
        DECIMAL montant_remise
        DECIMAL montant_total
        VARCHAR statut
    }

    VEHICULE ||--o{ LOCATION : "fait l'objet de"
    CLIENT ||--o{ LOCATION : "effectue"
```

---

## 3. Séquence — Création d'une Location (Remise > 7j & Blocage)

```mermaid
sequenceDiagram
    actor Agent as Agent d'Agence
    participant UI as LocationController (JavaFX)
    participant Svc as LocationService
    participant VDAO as VehiculeDAO
    participant LDAO as LocationDAO
    participant DB as Base SQL (3 Tables)

    Agent->>UI: Choisit Client, Véhicule, dateDebut, dateFin
    UI->>Svc: creerLocation(clientId, vehiculeId, debut, fin)
    Svc->>VDAO: findById(vehiculeId)
    VDAO->>DB: SELECT * FROM vehicule WHERE id = ?
    DB-->>VDAO: Vehicule
    VDAO-->>Svc: Vehicule

    alt dateFin <= dateDebut
        Svc-->>UI: throws BusinessException("dateFin doit être > dateDebut")
        UI-->>Agent: Alerte JavaFX
    else vehicule.statut == LOUE
        Svc-->>UI: throws BusinessException("Véhicule déjà loué")
        UI-->>Agent: Alerte JavaFX (Blocage)
    else Valide et DISPONIBLE
        Svc->>Svc: jours = fin - debut | remise 10% si jours > 7
        Svc->>LDAO: INSERT location (EN_COURS, montantTotal)
        LDAO->>DB: INSERT INTO location ...
        Svc->>VDAO: updateStatut(vehiculeId, LOUE)
        VDAO->>DB: UPDATE vehicule SET statut = 'LOUE'
        Svc-->>UI: Location créée (COMMIT)
        UI-->>Agent: Confirmation + rafraîchissement temps réel
    end
```

---

## 4. Séquence — Clôture d'une Location

```mermaid
sequenceDiagram
    actor Agent as Agent d'Agence
    participant UI as LocationController (JavaFX)
    participant Svc as LocationService
    participant LDAO as LocationDAO
    participant VDAO as VehiculeDAO
    participant DB as Base SQL

    Agent->>UI: Sélectionne location EN_COURS -> "Clôturer"
    UI->>Svc: cloturerLocation(locationId)
    Svc->>LDAO: findById(locationId)
    LDAO->>DB: SELECT * FROM location WHERE id = ?
    DB-->>Svc: Location

    alt Déjà CLOTUREE
        Svc-->>UI: throws BusinessException("Déjà clôturée")
        UI-->>Agent: Alerte JavaFX
    else EN_COURS
        Svc->>LDAO: UPDATE location SET statut='CLOTUREE', date_cloture_reelle=NOW
        Svc->>VDAO: UPDATE vehicule SET statut='DISPONIBLE'
        Svc-->>UI: Location clôturée (COMMIT)
        UI-->>Agent: Véhicule de retour dans "Disponibles"
    end
```

---

## 5. États-Transitions — Véhicule et Location

```mermaid
stateDiagram-v2
    [*] --> DISPONIBLE : Ajout véhicule
    DISPONIBLE --> LOUE : creerLocation() [dateFin > dateDebut]
    LOUE --> DISPONIBLE : cloturerLocation()
    LOUE --> LOUE : Tentative location / suppression [BusinessException]
    DISPONIBLE --> [*] : Suppression (si aucun historique)
```

```mermaid
stateDiagram-v2
    [*] --> EN_COURS : creerLocation() [remise 10% si > 7j]\nvehicule -> LOUE
    EN_COURS --> CLOTUREE : cloturerLocation()\nvehicule -> DISPONIBLE
    CLOTUREE --> [*]
```

---

## 6. Architecture en Couches (JavaFX + Service + DAO)

```mermaid
flowchart TD
    UI["Écrans JavaFX (FXML + CSS)<br/>Catalogue Véhicules | Gestion Clients | Création/Clôture Location"]
    CTRL["Contrôleurs JavaFX<br/>MainController | VehiculeController | ClientController | LocationController"]
    SVC["Couche Métier (Services)<br/>VehiculeService | ClientService | LocationService"]
    EXC["BusinessException<br/>(Dates, Véhicule loué, Unicité, Suppression)"]
    DAO["Couche DAO (JDBC + Transactions)<br/>VehiculeDAO | ClientDAO | LocationDAO"]
    DB[("Base SQL (3 Tables)<br/>vehicule | client | location")]

    UI --> CTRL
    CTRL --> SVC
    SVC -. throws .-> EXC
    CTRL -. catch & Alert .-> EXC
    SVC --> DAO
    DAO --> DB
```
