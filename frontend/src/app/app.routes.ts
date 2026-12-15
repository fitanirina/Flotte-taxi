import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth.guard';
import { LayoutComponent } from './layout/layout.component';
import { LoginComponent } from './pages/login/login.component';

/** Rôles autorisés sur les modules de gestion de la flotte. */
const MANAGERS = ['ADMIN', 'MANAGER'] as const;
/** Rôles pouvant agir sur le cycle de vie des courses. */
const DISPATCH = ['DISPATCHER', 'MANAGER', 'ADMIN'] as const;
/** Tous les rôles (l'utilisateur USER ne voit que ses courses côté serveur). */
const EVERYONE = ['ADMIN', 'MANAGER', 'DISPATCHER', 'USER'] as const;

/**
 * Routes de l'application (chargement paresseux des pages),
 * protégées par connexion + contrôle de rôle.
 */
export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./pages/dashboard/dashboard.component').then(
            (m) => m.DashboardComponent,
          ),
      },
      // === Courses =========================================================
      {
        path: 'rides',
        canActivate: [roleGuard],
        data: { roles: EVERYONE },
        loadComponent: () =>
          import('./pages/rides/rides-list.component').then(
            (m) => m.RidesListComponent,
          ),
      },
      {
        path: 'rides/new',
        canActivate: [roleGuard],
        data: { roles: EVERYONE },
        loadComponent: () =>
          import('./pages/rides/ride-form.component').then(
            (m) => m.RideFormComponent,
          ),
      },
      {
        path: 'rides/:id',
        canActivate: [roleGuard],
        data: { roles: EVERYONE },
        loadComponent: () =>
          import('./pages/rides/ride-detail.component').then(
            (m) => m.RideDetailComponent,
          ),
      },
      // === Chauffeurs ======================================================
      {
        path: 'drivers',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/drivers/drivers-list.component').then(
            (m) => m.DriversListComponent,
          ),
      },
      {
        path: 'drivers/new',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/drivers/driver-form.component').then(
            (m) => m.DriverFormComponent,
          ),
      },
      {
        path: 'drivers/:id/edit',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/drivers/driver-form.component').then(
            (m) => m.DriverFormComponent,
          ),
      },
      // === Véhicules =======================================================
      {
        path: 'vehicles',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/vehicles/vehicles-list.component').then(
            (m) => m.VehiclesListComponent,
          ),
      },
      {
        path: 'vehicles/new',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/vehicles/vehicle-form.component').then(
            (m) => m.VehicleFormComponent,
          ),
      },
      {
        path: 'vehicles/:id/edit',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/vehicles/vehicle-form.component').then(
            (m) => m.VehicleFormComponent,
          ),
      },
      // === Clients =========================================================
      {
        path: 'clients',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/clients/clients-list.component').then(
            (m) => m.ClientsListComponent,
          ),
      },
      {
        path: 'clients/new',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/clients/client-form.component').then(
            (m) => m.ClientFormComponent,
          ),
      },
      {
        path: 'clients/:id/edit',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/clients/client-form.component').then(
            (m) => m.ClientFormComponent,
          ),
      },
      // === Planning ========================================================
      {
        path: 'planning',
        canActivate: [roleGuard],
        data: { roles: EVERYONE },
        loadComponent: () =>
          import('./pages/planning/planning.component').then(
            (m) => m.PlanningComponent,
          ),
      },
      // === Paiements =======================================================
      {
        path: 'payments',
        canActivate: [roleGuard],
        data: { roles: DISPATCH },
        loadComponent: () =>
          import('./pages/payments/payments.component').then(
            (m) => m.PaymentsComponent,
          ),
      },
      // === Dépenses / Maintenance ==========================================
      {
        path: 'expenses',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/expenses/expenses.component').then(
            (m) => m.ExpensesComponent,
          ),
      },
      {
        path: 'maintenance',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/maintenance/maintenance.component').then(
            (m) => m.MaintenanceComponent,
          ),
      },
      // === Profil ==========================================================
      {
        path: 'profile',
        loadComponent: () =>
          import('./pages/profile/profile.component').then(
            (m) => m.ProfileComponent,
          ),
      },
      // === Disponibilité / Statistiques / Paramètres =======================
      {
        path: 'availability',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/availability/availability.component').then(
            (m) => m.AvailabilityComponent,
          ),
      },
      {
        path: 'statistics',
        canActivate: [roleGuard],
        data: { roles: MANAGERS },
        loadComponent: () =>
          import('./pages/statistics/statistics.component').then(
            (m) => m.StatisticsComponent,
          ),
      },
      {
        path: 'settings',
        canActivate: [roleGuard],
        data: { roles: ['ADMIN'] },
        loadComponent: () =>
          import('./pages/settings/settings.component').then(
            (m) => m.SettingsComponent,
          ),
      },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
