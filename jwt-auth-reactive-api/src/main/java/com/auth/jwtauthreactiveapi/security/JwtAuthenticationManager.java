package com.auth.jwtauthreactiveapi.security;

import com.auth.jwtauthreactiveapi.service.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Component
public class JwtAuthenticationManager implements ReactiveAuthenticationManager {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationManager.class);

    private final JwtService jwtService;

    public JwtAuthenticationManager(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {
        String authToken = authentication.getCredentials().toString();

        try {
            if (!jwtService.validateToken(authToken)) {
                logger.debug("Token inválido o expirado");
                return Mono.empty();
            }

            String username = jwtService.extractUsername(authToken);
            String role = jwtService.extractRole(authToken);

            if (username == null || role == null) {
                logger.debug("Token no contiene información de usuario o rol");
                return Mono.empty();
            }

            // Crear authority con prefijo ROLE_
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    Collections.singletonList(authority)
            );

            logger.debug("Usuario autenticado exitosamente: {} con rol: {}", username, role);
            return Mono.just(auth);

        } catch (Exception e) {
            logger.error("Error durante la autenticación: {}", e.getMessage());
            return Mono.empty();
        }
    }
}

