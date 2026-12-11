package com.example.taxifleet.security;

import com.example.taxifleet.entity.Role;
import com.example.taxifleet.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Création et validation des jetons JWT.
 * - Access token  : court (30 min), porteur du nom d'utilisateur et du rôle.
 * - Refresh token : long (7 jours), identifiant (jti) stocké en base pour révocation.
 */
@Component
public class JwtService {

    private final SecretKey secretKey;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public JwtService(@Value("${app.security.jwt.secret}") String secret,
                      @Value("${app.security.jwt.access-ttl-minutes}") long accessTtlMinutes,
                      @Value("${app.security.jwt.refresh-ttl-days}") long refreshTtlDays) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtl = Duration.ofMinutes(accessTtlMinutes);
        this.refreshTtl = Duration.ofDays(refreshTtlDays);
    }

    /** Jeton d'accès : à envoyer dans l'en-tête "Authorization: Bearer ...". */
    public String createAccessToken(String username, Role role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .claim("role", role.name())
                .claim("typ", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(accessTtl)))
                .signWith(secretKey)
                .compact();
    }

    /** Jeton de rafraîchissement : son identifiant (jti) est stocké côté serveur. */
    public RefreshToken createRefreshToken(String username) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();
        String token = Jwts.builder()
                .subject(username)
                .id(jti)
                .claim("typ", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(refreshTtl)))
                .signWith(secretKey)
                .compact();
        return new RefreshToken(jti, token);
    }

    public Claims parseAccessToken(String token) {
        Claims claims = parse(token);
        if (!"access".equals(claims.get("typ", String.class))) {
            throw new InvalidTokenException("Jeton d'accès invalide");
        }
        return claims;
    }

    public Claims parseRefreshToken(String token) {
        Claims claims = parse(token);
        if (!"refresh".equals(claims.get("typ", String.class))) {
            throw new InvalidTokenException("Jeton de rafraîchissement invalide");
        }
        return claims;
    }

    /** Durée de validité du jeton de rafraîchissement (alignée sur la base). */
    public Duration getRefreshTtl() {
        return refreshTtl;
    }

    private Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new InvalidTokenException("Jeton expiré ou invalide");
        }
    }

    /** Couple (identifiant, jeton) du jeton de rafraîchissement. */
    public record RefreshToken(String jti, String token) {
    }
}
