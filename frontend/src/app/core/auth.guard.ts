import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

/** Vérifie que l'utilisateur est connecté, sinon redirection vers /login. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.isLoggedIn() ? true : router.createUrlTree(['/login']);
};

/**
 * Vérifie le rôle de l'utilisateur à partir des données de route
 * (`data: { roles: ['ADMIN', 'MANAGER'] }`), sinon redirection vers /dashboard.
 */
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const roles = route.data?.['roles'] as Role[] | undefined;
  if (!roles || roles.length === 0 || auth.hasAnyRole(roles)) {
    return true;
  }
  return router.createUrlTree(['/dashboard']);
};
