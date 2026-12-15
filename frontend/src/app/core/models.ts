// === Authentification et comptes ===========================================

/** Rôles du cahier des charges. */
export type Role = 'ADMIN' | 'MANAGER' | 'DISPATCHER' | 'USER';

/** Utilisateur connecté (renvoyé par le backend). */
export interface AuthUser {
  id: number;
  username: string;
  role: Role;
  firstName: string;
  lastName: string;
  fullName?: string;
  email?: string;
}

/** Réponse de POST /auth/login et /auth/refresh. */
export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  user: AuthUser;
}

/** Erreur renvoyée par le backend. */
export interface ApiError {
  code: string;
  message: string;
  details: string[];
  timestamp: string;
}

/** Libellés FR des rôles. */
export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Administrateur',
  MANAGER: 'Manager',
  DISPATCHER: 'Dispatcheur',
  USER: 'Client',
};

// === Statistiques et revenus ===============================================

/** Ventilation (par chauffeur ou par véhicule) d'un chiffre d'affaires. */
export interface RevenueBreakdown {
  id: number | null;
  label: string;
  rides: number;
  revenue: number;
  commission: number;
  driverIncome: number;
  share: number;
}

/** Statistique d'un jour. */
export interface DailyRevenue {
  day: string;
  rides: number;
  revenue: number;
}

/** GET /statistics/revenue. */
export interface RevenueResponse {
  from: string;
  to: string;
  rideCount: number;
  totalRevenue: number;
  totalCommission: number;
  totalDriverIncome: number;
  averagePerRide: number;
  byDriver: RevenueBreakdown[];
  byVehicle: RevenueBreakdown[];
  daily: DailyRevenue[];
}

/** Compteur par statut. */
export interface StatusCount {
  status: string;
  count: number;
}

/** Statistique d'un chauffeur. */
export interface DriverStat {
  id: number;
  name: string;
  rides: number;
  revenue: number;
}

/** GET /statistics/activity. */
export interface ActivityResponse {
  from: string;
  to: string;
  totalRides: number;
  ridesByStatus: StatusCount[];
  ridesByDriver: DriverStat[];
  mostActiveDriver: DriverStat | null;
  cancellationRate: number;
  cancelledRides: number;
  totalDistanceKm: number;
  averageDistanceKm: number;
  driversByStatus: StatusCount[];
}

/** GET /statistics/fleet. */
export interface FleetResponse {
  totalDrivers: number;
  availableDrivers: number;
  onCourseDrivers: number;
  driversByStatus: StatusCount[];
  totalVehicles: number;
  availableVehicles: number;
  vehiclesInMaintenance: number;
  vehiclesUnavailable: number;
  activeVehicles: number;
  vehiclesUsedInPeriod: number;
  utilizationRate: number;
}

// === Courses ===============================================================

/** Fiche détaillée : course + historique des statuts. */
export interface RideDetailResponse {
  ride: RideResponse;
  history: RideStatusHistoryItem[];
}

/** Une transition de statut (auteur + date tracés). */
export interface RideStatusHistoryItem {
  id: number;
  previousStatus: string | null;
  newStatus: string;
  note: string | null;
  changedAt: string;
  changedBy: string;
}

/** Candidat éligible classé par score décroissant. */
export interface CandidateResponse {
  driver: RideDriverSummary;
  vehicle: RideVehicleSummary | null;
  score: number;
  rank: number;
  explanation: string;
}

/** Résumé client dans une course. */
export interface RideClientSummary {
  id: number;
  firstName: string;
  lastName: string;
  companyName: string | null;
  phone: string;
}

/** Résumé chauffeur dans une course. */
export interface RideDriverSummary {
  id: number;
  firstName: string;
  lastName: string;
  phone: string;
  status: string;
  licenseNumber: string;
  licenseExpiryDate: string | null;
}

/** Résumé véhicule dans une course. */
export interface RideVehicleSummary {
  id: number;
  plateNumber: string;
  brand: string;
  model: string;
  capacity: number;
  status: string;
}

/** Course renvoyée par l'API. */
export interface RideResponse {
  id: number;
  reference: string;
  client: RideClientSummary;
  departureAddress: string;
  destinationAddress: string;
  estimatedDistanceKm: number | null;
  scheduledAt: string;
  passengers: number;
  estimatedFare: number | null;
  finalFare: number | null;
  supplement: number | null;
  discount: number | null;
  commissionAmount: number | null;
  driverIncome: number | null;
  actualDistanceKm: number | null;
  driver: RideDriverSummary | null;
  vehicle: RideVehicleSummary | null;
  status: string;
  cancellationReason: string | null;
  createdBy: string;
  createdAt: string;
  assignedAt: string | null;
  startedAt: string | null;
  finishedAt: string | null;
  cancelledAt: string | null;
  /** Type de course (lot 8). */
  rideType?: string;
  /** Mode de paiement relevé à l'achèvement. */
  paymentMethod?: string | null;
  /** Opérateur Mobile Money. */
  paymentOperator?: string | null;
}

/** Page standard de l'API. */
export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// === Modules CRUD ===========================================================

/** Véhicule résumé dans un chauffeur. */
export interface DriverVehicleSummary {
  id: number;
  plateNumber: string;
  brand: string;
  model: string;
  capacity: number;
  status: string;
}

/** Chauffeur renvoyé par l'API. */
export interface DriverResponse {
  id: number;
  firstName: string;
  lastName: string;
  phone: string;
  address: string | null;
  licenseNumber: string;
  licenseExpiryDate: string | null;
  hireDate: string | null;
  status: string;
  photoUrl: string | null;
  archived: boolean;
  vehicle: DriverVehicleSummary | null;
  createdAt: string;
  updatedAt: string;
  sector: string | null;
  licenseCategory: string | null;
}

/** Véhicule renvoyé par l'API. */
export interface VehicleResponse {
  id: number;
  plateNumber: string;
  brand: string;
  model: string;
  modelYear: number;
  capacity: number;
  mileage: number | null;
  status: string;
  inServiceDate: string | null;
  maintenanceNotes: string | null;
  archived: boolean;
  createdAt: string;
  updatedAt: string;
  fuelType: string | null;
  color: string | null;
  insuranceExpiry: string | null;
  inspectionExpiry: string | null;
}

/** Client renvoyé par l'API. */
export interface ClientResponse {
  id: number;
  firstName: string | null;
  lastName: string | null;
  companyName: string | null;
  phone: string;
  email: string | null;
  address: string | null;
  status: string;
  createdAt: string;
  updatedAt: string;
  sector: string | null;
  notes: string | null;
}

// === Disponibilité ==========================================================

/** Chauffeur non archivé (GET /fleet/availability). */
export interface DriverAvailability {
  id: number;
  name: string;
  status: string;
  licenseNumber: string;
  licenseExpiryDate: string | null;
  lastRideAt: string | null;
}

/** Véhicule non archivé (GET /fleet/availability). */
export interface VehicleAvailability {
  id: number;
  registrationPlate: string;
  brand: string;
  model: string;
  status: string;
  mileage: number | null;
  lastRideAt: string | null;
}

/** GET /fleet/availability. */
export interface AvailabilityResponse {
  drivers: DriverAvailability[];
  vehicles: VehicleAvailability[];
  generatedAt: string;
}

// === Paramètres =============================================================

/** Poids d'un critère de l'algorithme (GET/PUT /settings/scoring). */
export interface ScoringSetting {
  code: string;
  label: string;
  weight: number;
}

/** Paramètres financiers (GET/PUT /settings/finance). */
export interface FinanceSetting {
  commissionType: 'PERCENTAGE' | 'FIXED';
  commissionValue: number;
  currency: string;
  timezone: string;
}

// === Lot 10 : tarification, paiements, commissions ========================

/** Grille tarifaire (ligne unique). */
export interface PricingResponse {
  baseFare: number;
  pricePerKm: number;
  minimumFare: number;
  airportSurcharge: number;
  updatedAt: string | null;
}

/** Estimation serveur de tarif. */
export interface EstimateResponse {
  distanceKm: number;
  rideType: string | null;
  estimatedFare: number;
}

/** Paiement enregistré manuellement. */
export interface PaymentResponse {
  id: number;
  ride: { id: number; reference: string };
  amount: number;
  method: string;
  operator: string | null;
  reference: string | null;
  receivedAt: string;
  notes: string | null;
  recordedBy: string | null;
  createdAt: string;
}

/** Rapport de commissions (courses TERMINEE). */
export interface CommissionReportResponse {
  totalCommission: number;
  rideCount: number;
  byDriver: { id: number | null; label: string; rideCount: number; commission: number }[];
  byMonth: { month: string; rideCount: number; commission: number }[];
}

// === Lot 11 : dépenses, maintenance, rentabilité ===========================

/** Dépense d'exploitation. */
export interface ExpenseResponse {
  id: number;
  vehicle: { id: number; plateNumber: string; brand: string; model: string } | null;
  category: string;
  amount: number;
  expenseDate: string;
  description: string | null;
  recordedBy: string | null;
  createdAt: string;
}

/** Intervention de maintenance. */
export interface MaintenanceResponse {
  id: number;
  vehicle: { id: number; plateNumber: string; brand: string; model: string };
  taskType: string;
  description: string | null;
  plannedDate: string;
  status: string;
  cost: number | null;
  doneDate: string | null;
  createdAt: string;
}

/** Rentabilité par véhicule (recettes − dépenses). */
export interface ProfitabilityResponse {
  totalRevenue: number;
  totalExpenses: number;
  totalProfit: number;
  rideCount: number;
  byVehicle: {
    id: number | null;
    label: string;
    rideCount: number;
    revenue: number;
    expenses: number;
    profit: number;
  }[];
}

// === Lot 12 : planning + conflits =========================================

/** Créneau estimé d'une course dans un conflit. */
export interface PlanningRideSlot {
  id: number;
  reference: string;
  driverLabel: string | null;
  vehiclePlate: string | null;
  scheduledAt: string;
  estimatedEnd: string;
  status: string;
}

/** Conflit de planning : chevauchement attribué (chauffeur et/ou véhicule). */
export interface PlanningConflictResponse {
  conflictType: 'DRIVER' | 'VEHICLE' | 'BOTH';
  rideA: PlanningRideSlot;
  rideB: PlanningRideSlot;
  overlapStart: string;
  overlapEnd: string;
}
