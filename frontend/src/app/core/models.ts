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
