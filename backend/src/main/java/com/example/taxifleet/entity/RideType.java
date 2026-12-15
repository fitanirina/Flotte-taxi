package com.example.taxifleet.entity;

/**
 * Type de course (lot 8 FLOTTA) : permet de distinguer les
 * immédiates, les programmées, les transferts aéroport, etc.
 */
public enum RideType {
    /** Course immédiate (demande spontanée). */
    COURSE_IMMEDIATE,
    /** Course planifiée à l'avance. */
    COURSE_PROGRAMMEE,
    /** Transfert vers/depuis l'aéroport international d'Ivato. */
    TRANSFERT_AEROPORT,
    /** Trajet long (ex. Antananarivo → Toamasina). */
    COURSE_LONGUE_DISTANCE,
    /** Course privatisée (mariage, événement…). */
    COURSE_PRIVATISEE,
    /** Course au compte d'une entreprise cliente. */
    COURSE_ENTREPRISE
}
