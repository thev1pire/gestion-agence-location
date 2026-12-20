/* ==========================================================================
   AutoLoc Pro — Couche Métier Simulée (Service + BusinessException + Store)
   Reproduit fidèlement les 3 tables (Vehicule, Client, Location) et les
   règles de gestion définies dans analyse/gestionLocationVoitures.txt
   ========================================================================== */

const STORAGE_KEY = 'autoloc_csi_java_state_v1';
const SEUIL_REMISE_JOURS = 7;
const TAUX_REMISE_LONGUE_DUREE = 0.10; // 10% si nombreJours > 7

class BusinessException extends Error {
  constructor(codeErreur, message) {
    super(message);
    this.name = 'BusinessException';
    this.codeErreur = codeErreur;
  }
}

function getInitialData() {
  return {
    nextIds: { vehicule: 9, client: 6, location: 6 },
    vehicules: [
      { id: 1, immatriculation: '12345-A-26', marque: 'Dacia', modele: 'Logan', annee: 2024, categorie: 'Berline', carburant: 'Diesel', prixParJour: 300, statut: 'DISPONIBLE' },
      { id: 2, immatriculation: '67890-B-26', marque: 'Renault', modele: 'Clio 5', annee: 2024, categorie: 'Citadine', carburant: 'Essence', prixParJour: 350, statut: 'LOUE' },
      { id: 3, immatriculation: '11223-D-26', marque: 'Peugeot', modele: '2008', annee: 2025, categorie: 'SUV', carburant: 'Diesel', prixParJour: 500, statut: 'DISPONIBLE' },
      { id: 4, immatriculation: '44556-E-26', marque: 'Volkswagen', modele: 'Golf 8', annee: 2024, categorie: 'Berline', carburant: 'Diesel', prixParJour: 600, statut: 'LOUE' },
      { id: 5, immatriculation: '77889-A-26', marque: 'Peugeot', modele: '208', annee: 2023, categorie: 'Citadine', carburant: 'Essence', prixParJour: 320, statut: 'DISPONIBLE' },
      { id: 6, immatriculation: '33445-H-26', marque: 'Hyundai', modele: 'Tucson', annee: 2025, categorie: 'SUV', carburant: 'Hybride', prixParJour: 700, statut: 'LOUE' },
      { id: 7, immatriculation: '99001-B-26', marque: 'Dacia', modele: 'Duster', annee: 2024, categorie: 'SUV', carburant: 'Diesel', prixParJour: 450, statut: 'DISPONIBLE' },
      { id: 8, immatriculation: '55112-D-26', marque: 'Citroën', modele: 'Berlingo', annee: 2023, categorie: 'Utilitaire', carburant: 'Diesel', prixParJour: 400, statut: 'DISPONIBLE' }
    ],
    clients: [
      { id: 1, cin: 'AB123456', nom: 'Alami', prenom: 'Youssef', telephone: '06 61 22 33 44', email: 'y.alami@email.ma', numeroPermis: 'P-2019-88412', dateInscription: '2026-01-12' },
      { id: 2, cin: 'BK789012', nom: 'Idrissi', prenom: 'Sara', telephone: '06 62 45 78 90', email: 'sara.idrissi@email.ma', numeroPermis: 'P-2020-34109', dateInscription: '2026-02-04' },
      { id: 3, cin: 'CD345678', nom: 'Bennani', prenom: 'Karim', telephone: '06 63 11 98 22', email: 'k.bennani@email.ma', numeroPermis: 'P-2018-19204', dateInscription: '2026-02-19' },
      { id: 4, cin: 'EF901234', nom: 'Tazi', prenom: 'Salma', telephone: '06 64 80 15 63', email: 'salma.tazi@email.ma', numeroPermis: 'P-2021-55721', dateInscription: '2026-03-08' },
      { id: 5, cin: 'GH567890', nom: 'Mansouri', prenom: 'Amine', telephone: '06 65 39 40 12', email: 'a.mansouri@email.ma', numeroPermis: 'P-2022-77310', dateInscription: '2026-04-02' }
    ],
    locations: [
      {
        id: 1, vehiculeId: 2, clientId: 1,
        dateDebut: '2026-12-06', dateFin: '2026-12-11', dateClotureReelle: null,
        nombreJours: 5, prixParJourApplique: 350, tauxRemise: 0,
        montantBrut: 1750, montantRemise: 0, montantTotal: 1750, statut: 'EN_COURS'
      },
      {
        id: 2, vehiculeId: 4, clientId: 2,
        dateDebut: '2026-12-04', dateFin: '2026-12-14', dateClotureReelle: null,
        nombreJours: 10, prixParJourApplique: 600, tauxRemise: 0.10,
        montantBrut: 6000, montantRemise: 600, montantTotal: 5400, statut: 'EN_COURS'
      },
      {
        id: 3, vehiculeId: 6, clientId: 3,
        dateDebut: '2026-12-07', dateFin: '2026-12-10', dateClotureReelle: null,
        nombreJours: 3, prixParJourApplique: 700, tauxRemise: 0,
        montantBrut: 2100, montantRemise: 0, montantTotal: 2100, statut: 'EN_COURS'
      },
      {
        id: 4, vehiculeId: 1, clientId: 4,
        dateDebut: '2026-11-10', dateFin: '2026-11-20', dateClotureReelle: '2026-11-20',
        nombreJours: 10, prixParJourApplique: 300, tauxRemise: 0.10,
        montantBrut: 3000, montantRemise: 300, montantTotal: 2700, statut: 'CLOTUREE'
      },
      {
        id: 5, vehiculeId: 3, clientId: 1,
        dateDebut: '2026-11-22', dateFin: '2026-11-26', dateClotureReelle: '2026-11-26',
        nombreJours: 4, prixParJourApplique: 500, tauxRemise: 0,
        montantBrut: 2000, montantRemise: 0, montantTotal: 2000, statut: 'CLOTUREE'
      }
    ]
  };
}

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      const init = getInitialData();
      saveState(init);
      return init;
    }
    return JSON.parse(raw);
  } catch {
    return getInitialData();
  }
}

function saveState(state) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function resetDemoState() {
  const init = getInitialData();
  saveState(init);
  return init;
}

function formatMoney(val) {
  return new Intl.NumberFormat('fr-FR', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(val) + ' DH';
}

function diffDays(dateDebutStr, dateFinStr) {
  const d1 = new Date(dateDebutStr + 'T00:00:00');
  const d2 = new Date(dateFinStr + 'T00:00:00');
  return Math.round((d2 - d1) / (1000 * 60 * 60 * 24));
}

function todayISO() {
  const now = new Date();
  const y = now.getFullYear();
  const m = String(now.getMonth() + 1).padStart(2, '0');
  const d = String(now.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

function addDaysISO(baseISO, days) {
  const d = new Date(baseISO + 'T00:00:00');
  d.setDate(d.getDate() + days);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

/* ---------- Services Métier Simulés ---------- */
const AppService = {
  getStats() {
    const state = loadState();
    const totalVeh = state.vehicules.length;
    const dispo = state.vehicules.filter(v => v.statut === 'DISPONIBLE').length;
    const loues = state.vehicules.filter(v => v.statut === 'LOUE').length;
    const enCours = state.locations.filter(l => l.statut === 'EN_COURS').length;
    const ca = state.locations.reduce((acc, l) => acc + Number(l.montantTotal), 0);
    return { totalVeh, dispo, loues, enCours, ca, totalClients: state.clients.length };
  },

  /* --- VehiculeService --- */
  listerVehicules() {
    return loadState().vehicules;
  },

  ajouterOuModifierVehicule(payload) {
    const state = loadState();
    const immat = (payload.immatriculation || '').trim().toUpperCase();
    const marque = (payload.marque || '').trim();
    const modele = (payload.modele || '').trim();
    const prix = Number(payload.prixParJour);
    const annee = Number(payload.annee);

    if (!immat || !marque || !modele) {
      throw new BusinessException('ERR-00', 'Les champs Immatriculation, Marque et Modèle sont obligatoires.');
    }
    if (isNaN(prix) || prix <= 0) {
      throw new BusinessException('ERR-09', 'Le prix journalier doit être strictement supérieur à 0 DH.');
    }
    if (isNaN(annee) || annee < 1995 || annee > 2030) {
      throw new BusinessException('ERR-09', "L'année du véhicule doit être comprise entre 1995 et 2030.");
    }

    const dup = state.vehicules.find(v => v.immatriculation.toUpperCase() === immat && v.id !== payload.id);
    if (dup) {
      throw new BusinessException('ERR-08', `Un véhicule avec l'immatriculation « ${immat} » existe déjà dans le parc.`);
    }

    if (payload.id) {
      const existing = state.vehicules.find(v => v.id === payload.id);
      if (!existing) throw new BusinessException('ERR-01', 'Véhicule introuvable.');
      existing.immatriculation = immat;
      existing.marque = marque;
      existing.modele = modele;
      existing.annee = annee;
      existing.categorie = payload.categorie;
      existing.carburant = payload.carburant;
      existing.prixParJour = prix;
    } else {
      state.vehicules.unshift({
        id: state.nextIds.vehicule++,
        immatriculation: immat,
        marque,
        modele,
        annee,
        categorie: payload.categorie,
        carburant: payload.carburant,
        prixParJour: prix,
        statut: 'DISPONIBLE'
      });
    }
    saveState(state);
  },

  supprimerVehicule(id) {
    const state = loadState();
    const veh = state.vehicules.find(v => v.id === id);
    if (!veh) throw new BusinessException('ERR-01', 'Le véhicule sélectionné est introuvable.');
    if (veh.statut === 'LOUE') {
      throw new BusinessException('ERR-11', `Impossible de supprimer ${veh.marque} ${veh.modele} (${veh.immatriculation}) : ce véhicule est actuellement en cours de location.`);
    }
    const hasLoc = state.locations.some(l => l.vehiculeId === id);
    if (hasLoc) {
      throw new BusinessException('ERR-11', `Impossible de supprimer ${veh.marque} ${veh.modele} : des contrats de location historiques y sont rattachés (contrainte FK ON DELETE RESTRICT).`);
    }
    state.vehicules = state.vehicules.filter(v => v.id !== id);
    saveState(state);
  },

  /* --- ClientService --- */
  listerClients() {
    return loadState().clients;
  },

  ajouterOuModifierClient(payload) {
    const state = loadState();
    const cin = (payload.cin || '').trim().toUpperCase();
    const nom = (payload.nom || '').trim();
    const prenom = (payload.prenom || '').trim();
    const telephone = (payload.telephone || '').trim();
    const permis = (payload.numeroPermis || '').trim().toUpperCase();
    const email = (payload.email || '').trim();

    if (!cin || !nom || !prenom || !telephone || !permis) {
      throw new BusinessException('ERR-00', 'Les champs CIN, Nom, Prénom, Téléphone et N° Permis sont obligatoires.');
    }
    const dup = state.clients.find(c => (c.cin.toUpperCase() === cin || c.numeroPermis.toUpperCase() === permis) && c.id !== payload.id);
    if (dup) {
      throw new BusinessException('ERR-10', 'Un client possédant ce CIN ou ce numéro de permis existe déjà.');
    }

    if (payload.id) {
      const existing = state.clients.find(c => c.id === payload.id);
      if (!existing) throw new BusinessException('ERR-02', 'Client introuvable.');
      Object.assign(existing, { cin, nom, prenom, telephone, email, numeroPermis: permis });
    } else {
      state.clients.unshift({
        id: state.nextIds.client++,
        cin, nom, prenom, telephone, email,
        numeroPermis: permis,
        dateInscription: todayISO()
      });
    }
    saveState(state);
  },

  supprimerClient(id) {
    const state = loadState();
    const cli = state.clients.find(c => c.id === id);
    if (!cli) throw new BusinessException('ERR-02', 'Client introuvable.');
    const count = state.locations.filter(l => l.clientId === id).length;
    if (count > 0) {
      throw new BusinessException('ERR-12', `Impossible de supprimer ${cli.nom} ${cli.prenom} : ce client possède ${count} location(s) enregistrée(s) dans le système.`);
    }
    state.clients = state.clients.filter(c => c.id !== id);
    saveState(state);
  },

  /* --- LocationService --- */
  listerLocations() {
    const state = loadState();
    return state.locations.map(l => ({
      ...l,
      vehicule: state.vehicules.find(v => v.id === l.vehiculeId),
      client: state.clients.find(c => c.id === l.clientId)
    }));
  },

  calculerDevis(vehicule, dateDebut, dateFin) {
    if (!vehicule) {
      throw new BusinessException('ERR-01', 'Veuillez sélectionner un véhicule.');
    }
    if (!dateDebut || !dateFin) {
      throw new BusinessException('ERR-03', 'Les dates de début et de fin sont obligatoires.');
    }
    const nombreJours = diffDays(dateDebut, dateFin);
    if (nombreJours <= 0) {
      throw new BusinessException('ERR-04', 'La date de fin doit être strictement postérieure à la date de début (dateFin > dateDebut).');
    }
    const prixParJour = Number(vehicule.prixParJour);
    const montantBrut = nombreJours * prixParJour;
    const remiseAppliquee = nombreJours > SEUIL_REMISE_JOURS;
    const tauxRemise = remiseAppliquee ? TAUX_REMISE_LONGUE_DUREE : 0;
    const montantRemise = Math.round(montantBrut * tauxRemise * 100) / 100;
    const montantTotal = Math.round((montantBrut - montantRemise) * 100) / 100;
    return { nombreJours, prixParJour, tauxRemise, montantBrut, montantRemise, montantTotal, remiseAppliquee };
  },

  creerLocation(clientId, vehiculeId, dateDebut, dateFin) {
    const state = loadState();
    const client = state.clients.find(c => c.id === Number(clientId));
    const vehicule = state.vehicules.find(v => v.id === Number(vehiculeId));

    if (!client) throw new BusinessException('ERR-02', 'Veuillez sélectionner un client valide.');
    if (!vehicule) throw new BusinessException('ERR-01', 'Veuillez sélectionner un véhicule valide.');

    // Vérification cohérence dates + calcul tarifaire
    const devis = this.calculerDevis(vehicule, dateDebut, dateFin);

    // Blocage strict si véhicule déjà loué
    if (vehicule.statut === 'LOUE') {
      throw new BusinessException(
        'ERR-06',
        `Opération refusée : ${vehicule.marque} ${vehicule.modele} (${vehicule.immatriculation}) est déjà en cours de location (statut LOUE).`
      );
    }

    // Transaction atomique simulée : INSERT location + UPDATE vehicule -> LOUE
    const nouvelle = {
      id: state.nextIds.location++,
      vehiculeId: vehicule.id,
      clientId: client.id,
      dateDebut,
      dateFin,
      dateClotureReelle: null,
      nombreJours: devis.nombreJours,
      prixParJourApplique: devis.prixParJour,
      tauxRemise: devis.tauxRemise,
      montantBrut: devis.montantBrut,
      montantRemise: devis.montantRemise,
      montantTotal: devis.montantTotal,
      statut: 'EN_COURS'
    };

    state.locations.unshift(nouvelle);
    vehicule.statut = 'LOUE';
    saveState(state);
    return { ...nouvelle, vehicule, client };
  },

  cloturerLocation(locationId) {
    const state = loadState();
    const loc = state.locations.find(l => l.id === Number(locationId));
    if (!loc) throw new BusinessException('ERR-01', 'Location introuvable.');
    if (loc.statut === 'CLOTUREE') {
      throw new BusinessException('ERR-07', 'Cette location est déjà clôturée.');
    }

    const vehicule = state.vehicules.find(v => v.id === loc.vehiculeId);
    loc.statut = 'CLOTUREE';
    loc.dateClotureReelle = todayISO();
    if (vehicule) vehicule.statut = 'DISPONIBLE';

    saveState(state);
    return { ...loc, vehicule };
  }
};

/* ---------- UI Chrome : Barre Maquette CSI + KPIs Temps Réel + Alertes JavaFX ---------- */
function initMockupChrome(activePage) {
  // 1. Barre CSI en haut (8 interfaces complètes)
  const pages = [
    { href: 'accueil.html', id: 'accueil', label: '01. Accueil' },
    { href: 'index.html', id: 'vehicules', label: '02. Véhicules' },
    { href: 'vehicule-detail.html', id: 'vehicule-detail', label: '03. Fiche Véhicule' },
    { href: 'clients.html', id: 'clients', label: '04. Clients' },
    { href: 'client-detail.html', id: 'client-detail', label: '05. Fiche Client' },
    { href: 'locations.html', id: 'locations', label: '06. Locations' },
    { href: 'location-detail.html', id: 'location-detail', label: '07. Détails & Clôture' },
    { href: 'exceptions.html', id: 'exceptions', label: '08. BusinessException' }
  ];

  const bar = document.createElement('div');
  bar.className = 'mockup-bar';
  bar.id = 'mockupBar';
  bar.innerHTML = `
    <div class="mockup-bar-left">
      <span class="mockup-badge">Maquette CSI</span>
      <span>AutoLoc Pro — JavaFX Desktop (3 Tables + Service + BusinessException)</span>
    </div>
    <nav class="mockup-links">
      ${pages.map(p => `<a href="${p.href}" class="${activePage === p.id ? 'active' : ''}">${p.label}</a>`).join('')}
    </nav>
    <div class="mockup-bar-actions">
      <button class="mockup-btn" id="resetDemoBtn" title="Réinitialiser les données de démonstration">Réinitialiser Démo</button>
      <button class="mockup-btn primary" id="hideMockupBarBtn" title="Masquer cette barre pour des captures propres dans le rapport">Mode Capture</button>
    </div>
  `;

  const restoreBtn = document.createElement('button');
  restoreBtn.className = 'mockup-restore-btn';
  restoreBtn.id = 'restoreMockupBarBtn';
  restoreBtn.textContent = 'Afficher Barre Maquette';

  document.body.prepend(bar);
  document.body.appendChild(restoreBtn);

  document.getElementById('hideMockupBarBtn').addEventListener('click', () => {
    bar.classList.add('hidden');
    restoreBtn.style.display = 'block';
  });

  restoreBtn.addEventListener('click', () => {
    bar.classList.remove('hidden');
    restoreBtn.style.display = 'none';
  });

  document.getElementById('resetDemoBtn').addEventListener('click', () => {
    resetDemoState();
    window.location.reload();
  });

  // 2. Conteneur Modale JavaFX Alert
  if (!document.getElementById('fxAlertBackdrop')) {
    const modal = document.createElement('div');
    modal.className = 'fx-modal-backdrop';
    modal.id = 'fxAlertBackdrop';
    modal.innerHTML = `
      <div class="fx-dialog" role="dialog" aria-modal="true">
        <div class="fx-dialog-titlebar">
          <span id="fxDialogTitle">Alerte JavaFX</span>
          <span style="opacity:.6">✕</span>
        </div>
        <div class="fx-dialog-body">
          <div class="fx-dialog-icon warning" id="fxDialogIcon">!</div>
          <div>
            <div class="fx-dialog-code" id="fxDialogCode" style="display:none"></div>
            <div class="fx-dialog-header" id="fxDialogHeader"></div>
            <div class="fx-dialog-msg" id="fxDialogMsg"></div>
          </div>
        </div>
        <div class="fx-dialog-footer" id="fxDialogFooter"></div>
      </div>
    `;
    document.body.appendChild(modal);
  }

  refreshKpiStrip();
}

function refreshKpiStrip() {
  const stats = AppService.getStats();
  const map = {
    kpiTotalVeh: stats.totalVeh,
    kpiDispo: stats.dispo,
    kpiLoues: stats.loues,
    kpiEnCours: stats.enCours,
    kpiCA: formatMoney(stats.ca),
    sideVehCount: stats.dispo + '/' + stats.totalVeh,
    sideCliCount: stats.totalClients,
    sideLocCount: stats.enCours
  };
  Object.entries(map).forEach(([id, value]) => {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  });
}

function showFxAlert({ type = 'warning', title, header, message, code = null }) {
  const backdrop = document.getElementById('fxAlertBackdrop');
  const icon = document.getElementById('fxDialogIcon');
  const codeEl = document.getElementById('fxDialogCode');
  const footer = document.getElementById('fxDialogFooter');

  document.getElementById('fxDialogTitle').textContent = title || (type === 'success' ? 'Confirmation — JavaFX' : 'Règle Métier — BusinessException');
  document.getElementById('fxDialogHeader').textContent = header;
  document.getElementById('fxDialogMsg').textContent = message;

  icon.className = 'fx-dialog-icon ' + type;
  icon.textContent = type === 'success' ? '✓' : (type === 'confirm' ? '?' : '!');

  if (code) {
    codeEl.style.display = 'inline-block';
    codeEl.textContent = `BusinessException [${code}]`;
  } else {
    codeEl.style.display = 'none';
  }

  footer.innerHTML = `<button class="btn btn-primary" id="fxAlertOkBtn">OK</button>`;
  backdrop.classList.add('open');

  document.getElementById('fxAlertOkBtn').onclick = () => backdrop.classList.remove('open');
}

function showFxConfirm({ title = 'Confirmation — Clôture de Location', header, message, confirmLabel = 'Confirmer', onConfirm }) {
  const backdrop = document.getElementById('fxAlertBackdrop');
  const icon = document.getElementById('fxDialogIcon');
  const codeEl = document.getElementById('fxDialogCode');
  const footer = document.getElementById('fxDialogFooter');

  document.getElementById('fxDialogTitle').textContent = title;
  document.getElementById('fxDialogHeader').textContent = header;
  document.getElementById('fxDialogMsg').textContent = message;
  icon.className = 'fx-dialog-icon confirm';
  icon.textContent = '?';
  codeEl.style.display = 'none';

  footer.innerHTML = `
    <button class="btn btn-outline" id="fxConfirmCancelBtn">Annuler</button>
    <button class="btn btn-success" id="fxConfirmOkBtn">${confirmLabel}</button>
  `;
  backdrop.classList.add('open');

  document.getElementById('fxConfirmCancelBtn').onclick = () => backdrop.classList.remove('open');
  document.getElementById('fxConfirmOkBtn').onclick = () => {
    backdrop.classList.remove('open');
    if (onConfirm) onConfirm();
  };
}
