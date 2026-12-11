package com.example.taxifleet.entity;

/**
 * Statuts d'une course et transitions autorisées :
 *
 *   EN_ATTENTE ──assign──► ASSIGNEE ──start──► EN_COURS ──complete──► TERMINEE
 *       │                     │                   │
 *       └──────cancel──────────┴──────cancel───────┘──► ANNULEE (motif obligatoire)
 */
public enum RideStatus {
    /** Créée, en attente d'attribution. */
    EN_ATTENTE,
    /** Un chauffeur et un véhicule ont été attribués. */
    ASSIGNEE,
    /** La course est en cours. */
    EN_COURS,
    /** Terminée (montant final enregistré, ressources libérées). */
    TERMINEE,
    /** Annulée (motif obligatoire, ressources libérées). */
    ANNULEE
}
