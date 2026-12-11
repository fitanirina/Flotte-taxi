package com.example.taxifleet.exception;

import java.time.Instant;
import java.util.Map;

/**
 * Format stable de réponse d'erreur retourné par toute l'API.
 * Exemple : { "timestamp": "...", "status": 404, "code": "NOT_FOUND",
 *             "message": "...", "path": "/api/v1/drivers/99" }
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        Map<String, String> details) {

    public static ApiErrorResponse of(int status, String code, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, code, message, path, null);
    }

    public static ApiErrorResponse withDetails(int status, String code, String message,
                                               String path, Map<String, String> details) {
        return new ApiErrorResponse(Instant.now(), status, code, message, path, details);
    }
}
