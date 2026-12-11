package com.example.taxifleet.exception;

/** Identifiants de connexion incorrects → 401. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
