package com.example.taxifleet.entity;

/** Statuts possibles d'un chauffeur. */
public enum DriverStatus {
    /** Disponible pour une nouvelle course. */
    DISPONIBLE,
    /** En cours de course. */
    EN_COURSE,
    /** En pause (pause déjeuner, personnelle…). */
    EN_PAUSE,
    /** Temporairement indisponible. */
    INDISPONIBLE,
    /** Suspendu : ne sera jamais proposé à l'attribution. */
    SUSPENDU
}
