package com.example.taxifleet.exception;

/** Règle métier non respectée → 400. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
