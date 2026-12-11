package com.example.taxifleet.exception;

/** Jeton JWT absent, expiré ou invalide → 401. */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
