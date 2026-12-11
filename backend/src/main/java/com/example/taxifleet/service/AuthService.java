package com.example.taxifleet.service;

import com.example.taxifleet.dto.request.ChangePasswordRequest;
import com.example.taxifleet.dto.request.LoginRequest;
import com.example.taxifleet.dto.response.AuthResponse;
import com.example.taxifleet.dto.response.UserResponse;

public interface AuthService {

    /** Connexion : vérifie les identifiants et retourne les deux jetons. */
    AuthResponse login(LoginRequest request);

    /** Renouvellement : valide le jeton de rafraîchissement et le remplace (rotation). */
    AuthResponse refresh(String refreshToken);

    /** Déconnexion : révoque le jeton de rafraîchissement côté serveur. */
    void logout(String username);

    /** Changement du mot de passe de l'utilisateur connecté. */
    void changePassword(String username, ChangePasswordRequest request);

    /** Profil de l'utilisateur connecté. */
    UserResponse getCurrentUser(String username);
}
