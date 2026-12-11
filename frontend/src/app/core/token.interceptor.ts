import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Intercepteur JWT :
 * - ajoute le jeton d'accès à chaque requête API ;
 * - sur 401, tente un rafraîchissement du jeton puis rejoue la requête ;
 * - si le rafraîchissement échoue, déconnecte l'utilisateur.
 */
export const tokenInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const isAuthCall = req.url.includes('/auth/');
  const token = auth.getToken();

  if (token && !isAuthCall) {
    req = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });
  }

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      // 401 hors appels d'authentification et hors tentative déjà effectuée
      if (err.status !== 401 || isAuthCall || req.headers.has('X-Refresh-Tried')) {
        return throwError(() => err);
      }
      return auth.refresh().pipe(
        switchMap(() => {
          const replay = req.clone({
            setHeaders: { Authorization: `Bearer ${auth.getToken()}` },
            headers: req.headers.set('X-Refresh-Tried', '1'),
          });
          return next(replay);
        }),
        catchError(() => {
          auth.logout();
          return throwError(() => err);
        })
      );
    })
  );
};
