package com.example.taxifleet.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Accès au nom d'utilisateur de la requête courante (journalisation). */
public final class CurrentUser {

    private CurrentUser() {
    }

    /**
     * Nom d'utilisateur connecté, ou "system" si aucune authentification
     * (utile pour les écritures d'historique : changed_by).
     */
    public static String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "system";
        }
        String name = authentication.getName();
        if (name == null || name.isBlank() || "anonymousUser".equals(name)) {
            return "system";
        }
        return name;
    }

    /** Vrai si l'utilisateur connecté possède le rôle donné (ex. "USER"). */
    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }
}
