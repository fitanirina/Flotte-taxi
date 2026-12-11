package com.example.taxifleet.entity;

/**
 * Rôles des utilisateurs de l'application.
 */
public enum Role {
    /** Administrateur : comptes, rôles et paramètres. */
    ADMIN,
    /** Manager : gestion complète de la flotte et des rapports. */
    MANAGER,
    /** Dispatcher : création des courses et attribution. */
    DISPATCHER,
    /** Utilisateur simple : création de demandes et consultation limitée. */
    USER
}
