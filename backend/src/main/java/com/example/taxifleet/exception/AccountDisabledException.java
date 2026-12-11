package com.example.taxifleet.exception;

/** Compte désactivé par un administrateur → 403. */
public class AccountDisabledException extends RuntimeException {

    public AccountDisabledException(String message) {
        super(message);
    }
}
