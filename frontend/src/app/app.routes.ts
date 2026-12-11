import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { LayoutComponent } from './layout/layout.component';
import { LoginComponent } from './pages/login/login.component';

/**
 * Routes de l'application (chargement paresseux des pages).
 * Toutes les pages principales passent par le layout (menu + barre).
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
      // Lots 6 et 7 : /rides, /drivers, /vehicles, /clients,
      // /availability, /statistics, /settings
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
