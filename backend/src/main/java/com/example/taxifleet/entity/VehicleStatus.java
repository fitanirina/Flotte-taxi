package com.example.taxifleet.entity;

/** Statuts possibles d'un véhicule. */
public enum VehicleStatus {
    /** Disponible pour une nouvelle course. */
    DISPONIBLE,
    /** En cours de course. */
    EN_COURSE,
    /** En maintenance : interdit à l'attribution. */
    MAINTENANCE,
    /** Hors service : interdit à l'attribution. */
    HORS_SERVICE
}
