// JwtAuthReactiveApiApplication.java
package com.auth.jwtauthreactiveapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import reactor.core.publisher.Hooks;

@SpringBootApplication
@EnableR2dbcRepositories
public class JwtAuthReactiveApiApplication {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthReactiveApiApplication.class);

    public static void main(String[] args) {
        // Habilitar debug en desarrollo (opcional)
        // Hooks.onOperatorDebug();

        logger.info("Iniciando JWT Auth Reactive API...");

        SpringApplication.run(JwtAuthReactiveApiApplication.class, args);

        logger.info("JWT Auth Reactive API iniciada exitosamente");
        logger.info("Documentación disponible en: http://localhost:8080/actuator");
        logger.info("Endpoints principales:");
        logger.info("  - POST /api/auth/register - Registro de usuarios");
        logger.info("  - POST /api/auth/login - Inicio de sesión");
        logger.info("  - GET /api/auth/profile - Perfil del usuario");
        logger.info("  - GET /api/users - Lista de usuarios (ADMIN)");
    }
}
