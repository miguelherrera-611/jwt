package com.auth.jwtauthreactiveapi.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    private static final Logger logger = LoggerFactory.getLogger(JwtService.class);

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @Value("${jwt.refresh-expiration}")
    private Long refreshExpiration;

    // Extraer información del token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    public String extractEmail(String token) {
        return extractClaim(token, claims -> claims.get("email", String.class));
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            logger.error("Token expirado: {}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            logger.error("Token no soportado: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            logger.error("Token malformado: {}", e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            logger.error("Token vacío o nulo: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error al procesar token: {}", e.getMessage());
            throw e;
        }
    }

    // Verificar si el token está expirado
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Generar token de acceso
    public String generateToken(Long userId, String username, String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("email", email);
        claims.put("role", role);
        return createToken(claims, username, jwtExpiration);
    }

    // Generar token de refresh
    public String generateRefreshToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("type", "refresh");
        return createToken(claims, username, refreshExpiration);
    }

    private String createToken(Map<String, Object> claims, String subject, Long expiration) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSignInKey())
                .compact();
    }

    // Validar token con username
    public Boolean validateToken(String token, String username) {
        try {
            final String tokenUsername = extractUsername(token);
            return (tokenUsername.equals(username) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Error validando token para usuario {}: {}", username, e.getMessage());
            return false;
        }
    }

    // Validar token sin username
    public Boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Error validando token: {}", e.getMessage());
            return false;
        }
    }

    // Verificar si es un token de refresh
    public Boolean isRefreshToken(String token) {
        try {
            String tokenType = extractClaim(token, claims -> claims.get("type", String.class));
            return "refresh".equals(tokenType);
        } catch (Exception e) {
            return false;
        }
    }

    // Obtener fecha de expiración como LocalDateTime
    public LocalDateTime getExpirationDate() {
        return LocalDateTime.now().plusSeconds(jwtExpiration / 1000);
    }

    public LocalDateTime getRefreshExpirationDate() {
        return LocalDateTime.now().plusSeconds(refreshExpiration / 1000);
    }

    // Obtener fecha de expiración de un token específico
    public LocalDateTime getTokenExpirationDate(String token) {
        Date expiration = extractExpiration(token);
        return expiration.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    // Obtener tiempo restante del token en segundos
    public Long getTokenRemainingTime(String token) {
        Date expiration = extractExpiration(token);
        Date now = new Date();
        return (expiration.getTime() - now.getTime()) / 1000;
    }

    // Generar clave de firma
    private SecretKey getSignInKey() {
        byte[] keyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Obtener información completa del token
    public TokenInfo getTokenInfo(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return new TokenInfo(
                    claims.getSubject(),
                    claims.get("userId", Long.class),
                    claims.get("email", String.class),
                    claims.get("role", String.class),
                    claims.getIssuedAt(),
                    claims.getExpiration(),
                    claims.get("type", String.class)
            );
        } catch (Exception e) {
            logger.error("Error obteniendo información del token: {}", e.getMessage());
            return null;
        }
    }

    // Renovar token de acceso usando refresh token
    public String renewAccessToken(String refreshToken) {
        try {
            if (!validateToken(refreshToken) || !isRefreshToken(refreshToken)) {
                throw new IllegalArgumentException("Token de refresh inválido");
            }

            String username = extractUsername(refreshToken);
            Long userId = extractUserId(refreshToken);

            // Aquí necesitarías obtener la información actualizada del usuario
            // Por ahora, generamos un token básico
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);

            return createToken(claims, username, jwtExpiration);

        } catch (Exception e) {
            logger.error("Error renovando token de acceso: {}", e.getMessage());
            throw new IllegalArgumentException("No se pudo renovar el token");
        }
    }

    // Clase interna para información del token
    public static class TokenInfo {
        private final String username;
        private final Long userId;
        private final String email;
        private final String role;
        private final Date issuedAt;
        private final Date expiration;
        private final String type;

        public TokenInfo(String username, Long userId, String email, String role,
                         Date issuedAt, Date expiration, String type) {
            this.username = username;
            this.userId = userId;
            this.email = email;
            this.role = role;
            this.issuedAt = issuedAt;
            this.expiration = expiration;
            this.type = type;
        }

        // Getters
        public String getUsername() { return username; }
        public Long getUserId() { return userId; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public Date getIssuedAt() { return issuedAt; }
        public Date getExpiration() { return expiration; }
        public String getType() { return type; }

        @Override
        public String toString() {
            return "TokenInfo{" +
                    "username='" + username + '\'' +
                    ", userId=" + userId +
                    ", email='" + email + '\'' +
                    ", role='" + role + '\'' +
                    ", issuedAt=" + issuedAt +
                    ", expiration=" + expiration +
                    ", type='" + type + '\'' +
                    '}';
        }
    }
}