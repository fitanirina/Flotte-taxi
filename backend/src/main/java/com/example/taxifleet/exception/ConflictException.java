package com.example.taxifleet.exception;

/** Conflit (doublon, ressource déjà utilisée) → 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
