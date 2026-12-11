package com.example.taxifleet.service.impl;

import com.example.taxifleet.dto.request.ChangePasswordRequest;
import com.example.taxifleet.dto.request.LoginRequest;
import com.example.taxifleet.dto.response.AuthResponse;
import com.example.taxifleet.dto.response.UserResponse;
import com.example.taxifleet.entity.User;
import com.example.taxifleet.exception.AccountDisabledException;
import com.example.taxifleet.exception.BusinessException;
import com.example.taxifleet.exception.InvalidCredentialsException;
import com.example.taxifleet.exception.InvalidTokenException;
import com.example.taxifleet.exception.ResourceNotFoundException;
import com.example.taxifleet.mapper.UserMapper;
import com.example.taxifleet.repository.UserRepository;
import com.example.taxifleet.security.JwtService;
import com.example.taxifleet.service.AuthService;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new InvalidCredentialsException("Identifiants incorrects"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Identifiants incorrects");
        }
        if (!user.isEnabled()) {
            throw new AccountDisabledException("Ce compte a été désactivé par un administrateur");
        }
        return issueTokens(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String refreshToken) {
        Claims claims = jwtService.parseRefreshToken(refreshToken);

        User user = userRepository.findByUsername(claims.getSubject())
                .orElseThrow(() -> new InvalidTokenException("Session expirée, veuillez vous reconnecter"));

        if (!user.isEnabled()) {
            throw new AccountDisabledException("Ce compte a été désactivé par un administrateur");
        }
        // Le jeton doit être celui stocké en base (révocable par logout)
        if (claims.getId() == null
                || !claims.getId().equals(user.getRefreshTokenJti())
                || user.getRefreshTokenExpiresAt() == null
                || user.getRefreshTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Session expirée, veuillez vous reconnecter");
        }
        // Rotation : on émet de nouveaux jetons et on remplace l'ancien identifiant
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String username) {
        User user = findUser(username);
        user.setRefreshTokenJti(null);
        user.setRefreshTokenExpiresAt(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = findUser(username);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BusinessException("Le mot de passe actuel est incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        // Le changement de mot de passe invalide les sessions existantes
        user.setRefreshTokenJti(null);
        user.setRefreshTokenExpiresAt(null);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String username) {
        return UserMapper.toResponse(findUser(username));
    }

    // --- Méthodes internes ------------------------------------------------

    /** Génère les jetons, enregistre l'identifiant du refresh en base et renvoie la réponse. */
    private AuthResponse issueTokens(User user) {
        JwtService.RefreshToken refresh = jwtService.createRefreshToken(user.getUsername());

        user.setRefreshTokenJti(refresh.jti());
        user.setRefreshTokenExpiresAt(LocalDateTime.now().plus(jwtService.getRefreshTtl()));
        userRepository.save(user);

        String accessToken = jwtService.createAccessToken(user.getUsername(), user.getRole());
        return new AuthResponse(accessToken, refresh.token(), UserMapper.toResponse(user));
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username));
    }
}
