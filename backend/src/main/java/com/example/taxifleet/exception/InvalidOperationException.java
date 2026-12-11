package com.example.taxifleet.exception;

/** Opération interdite par l'état actuel de la ressource (ex. transition de statut) → 409. */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
