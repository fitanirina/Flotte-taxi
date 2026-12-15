// Libellés français et formatage partagés par toutes les pages.

/** Statuts de course. */
export const RIDE_STATUS_LABELS: Record<string, string> = {
  EN_ATTENTE: 'En attente',
  ASSIGNEE: 'Assignée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
  ANNULEE: 'Annulée',
};

/** Statuts de chauffeur. */
export const DRIVER_STATUS_LABELS: Record<string, string> = {
  DISPONIBLE: 'Disponible',
  EN_COURSE: 'En course',
  EN_PAUSE: 'En pause',
  INDISPONIBLE: 'Indisponible',
  SUSPENDU: 'Suspendu',
};

/** Statuts de véhicule. */
export const VEHICLE_STATUS_LABELS: Record<string, string> = {
  DISPONIBLE: 'Disponible',
  EN_COURSE: 'En course',
  MAINTENANCE: 'En maintenance',
  HORS_SERVICE: 'Hors service',
};

/** Statuts de client. */
export const CLIENT_STATUS_LABELS: Record<string, string> = {
  ACTIF: 'Actif',
  INACTIF: 'Inactif',
};

/** Options de filtre de validité du permis. */
export const LICENSE_FILTERS = [
  { value: '', label: 'Tous les permis' },
  { value: 'VALID', label: 'Valides' },
  { value: 'EXPIRING_SOON', label: 'Expirent bientôt' },
  { value: 'EXPIRED', label: 'Expirés' },
];

/** Montant en ariary : « 20 000 Ar ». */
export function formatMga(value: number | null | undefined): string {
  if (value === null || value === undefined) {
    return '—';
  }
  return `${new Intl.NumberFormat('fr-FR').format(value)} Ar`;
}

/** Date ISO → date FR courte (jj/mm/aaaa). */
export function formatDate(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  return new Date(iso).toLocaleDateString('fr-FR');
}

/** Date ISO → date et heure FR. */
export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  return new Date(iso).toLocaleString('fr-FR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

/** Types de course (lot 8 FLOTTA). */
export const RIDE_TYPE_LABELS: Record<string, string> = {
  COURSE_IMMEDIATE: 'Course immédiate',
  COURSE_PROGRAMMEE: 'Course programmée',
  TRANSFERT_AEROPORT: 'Transfert aéroport',
  COURSE_LONGUE_DISTANCE: 'Longue distance',
  COURSE_PRIVATISEE: 'Course privatisée',
  COURSE_ENTREPRISE: 'Course entreprise',
};

/** Modes de paiement (marché malgache). */
export const PAYMENT_METHOD_LABELS: Record<string, string> = {
  ESPECES: 'Espèces',
  MOBILE_MONEY: 'Mobile Money',
  CARTE_BANCAIRE: 'Carte bancaire',
  VIREMENT: 'Virement',
  AUTRE: 'Autre',
};

/** Opérateurs Mobile Money à Madagascar. */
export const MOBILE_MONEY_LABELS: Record<string, string> = {
  MVOLA: 'MVola',
  ORANGE_MONEY: 'Orange Money',
  AIRTEL_MONEY: 'Airtel Money',
};

/** Carburants des véhicules. */
export const FUEL_TYPE_LABELS: Record<string, string> = {
  ESSENCE: 'Essence',
  DIESEL: 'Diesel',
  HYBRIDE: 'Hybride',
  ELECTRIQUE: 'Électrique',
};

/** Catégories de dépenses. */
export const EXPENSE_CATEGORY_LABELS: Record<string, string> = {
  CARBURANT: 'Carburant',
  ENTRETIEN: 'Entretien',
  REPARATION: 'Réparation',
  ASSURANCE: 'Assurance',
  TAXES: 'Taxes',
  AUTRE: 'Autre',
};

/** Types d'intervention de maintenance. */
export const MAINTENANCE_TYPE_LABELS: Record<string, string> = {
  VIDANGE: 'Vidange',
  PNEUS: 'Pneus',
  FREINAGE: 'Freinage',
  CLIMATISATION: 'Climatisation',
  VISITE_TECHNIQUE: 'Visite technique',
  ASSURANCE: 'Assurance',
  AUTRE: 'Autre',
};

/** Statuts du plan de maintenance. */
export const MAINTENANCE_STATUS_LABELS: Record<string, string> = {
  PLANIFIEE: 'Planifiée',
  EN_COURS: 'En cours',
  TERMINEE: 'Terminée',
};
