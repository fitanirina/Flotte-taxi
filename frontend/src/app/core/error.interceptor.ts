import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, throwError } from 'rxjs';

/**
 * Intercepteur d'erreurs : transforme les réponses d'erreur du backend
 * en messages français affichés dans une barre de notification.
 * (Le rafraîchissement de jeton géré silencieusement sur /auth/refresh
 * n'affiche pas de notification.)
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const snack = inject(MatSnackBar);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (!req.url.includes('/auth/refresh')) {
        snack.open(messageFor(err), 'Fermer', { duration: 7000 });
      }
      return throwError(() => err);
    })
  );
};

/** Traduit une erreur HTTP en message français. */
function messageFor(err: HttpErrorResponse): string {
  // Le backend renvoie { code, message, details }
  const body = err.error;
  //0 (coupe), 502/503/504 (proxy sans backend) : le backend n'est pas là.
  if (err.status === 0 || err.status === 502 || err.status === 503 || err.status === 504) {
    return 'Serveur injoignable : le backend (port 8280) n’est pas encore prêt ou n’est pas démarré. ' +
      'Patientez ~1 minute (1er lancement : compilation incluse), puis réessayez. ' +
      'Si ça persiste, vérifiez la fenêtre « Flotte-taxi - API 8280 ».';
  }
  if (body && typeof body === 'object' && typeof body.message === 'string' && body.message) {
    return body.message;
  }
  switch (err.status) {
    case 400:
      return 'Requête invalide. Vérifiez les informations saisies.';
    case 401:
      return 'Session expirée ou identifiants invalides. Veuillez vous reconnecter.';
    case 403:
      return "Vous n'avez pas les droits nécessaires pour cette action.";
    case 404:
      return 'Ressource introuvable.';
    case 409:
      return 'Conflit : cette opération n’est pas possible en l’état.';
    default:
      return `Erreur ${err.status} : une erreur inattendue est survenue.`;
  }
}
