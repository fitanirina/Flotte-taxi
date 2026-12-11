package com.example.taxifleet.dto.request;

/**
 * Filtre de validité du permis de conduire (recherche des chauffeurs) :
 * - EXPIRED        : permis déjà expiré
 * - EXPIRING_SOON  : expire dans les 30 prochains jours
 * - VALID          : valide au-delà de 30 jours
 */
public enum LicenseFilter {
    VALID,
    EXPIRING_SOON,
    EXPIRED
}
