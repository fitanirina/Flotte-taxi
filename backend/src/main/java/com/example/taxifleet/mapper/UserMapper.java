package com.example.taxifleet.mapper;

import com.example.taxifleet.dto.response.UserResponse;
import com.example.taxifleet.entity.User;

/** Transforme l'entité User en DTO de réponse (jamais d'entité renvoyée telle quelle). */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                firstNameOf(user.getFullName()),
                lastNameOf(user.getFullName()),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled(),
                user.getCreatedAt());
    }

    /** Prénom = premier mot du nom complet. */
    private static String firstNameOf(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        int space = fullName.indexOf(' ');
        return space < 0 ? fullName : fullName.substring(0, space);
    }

    /** Nom de famille = reste du nom complet (vide s'il n'y a qu'un mot). */
    private static String lastNameOf(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "";
        }
        int space = fullName.indexOf(' ');
        return space < 0 ? "" : fullName.substring(space + 1).trim();
    }
}
