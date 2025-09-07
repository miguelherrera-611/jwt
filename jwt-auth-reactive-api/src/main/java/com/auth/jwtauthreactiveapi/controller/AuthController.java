package com.auth.jwtauthreactiveapi.controller;

import com.auth.jwtauthreactiveapi.dto.request.LoginRequest;
import com.auth.jwtauthreactiveapi.dto.request.RegisterRequest;
import com.auth.jwtauthreactiveapi.dto.response.ApiResponse;
import com.auth.jwtauthreactiveapi.dto.response.AuthResponse;
import com.auth.jwtauthreactiveapi.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Endpoint para registro de usuarios
     */
    @PostMapping("/register")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> register(@Valid @RequestBody RegisterRequest request) {
        logger.info("POST /api/auth/register - Registrando usuario: {}", request.getUsername());

        return authService.register(request)
                .map(authResponse -> {
                    logger.info("Usuario registrado exitosamente: {}", request.getUsername());
                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body(ApiResponse.success("Usuario registrado exitosamente", authResponse));
                })
                .doOnError(error -> logger.error("Error en registro: {}", error.getMessage()));
    }

    /**
     * Endpoint para inicio de sesión
     */
    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> login(@Valid @RequestBody LoginRequest request) {
        logger.info("POST /api/auth/login - Iniciando sesión: {}", request.getUsername());

        return authService.login(request)
                .map(authResponse -> {
                    logger.info("Login exitoso para usuario: {}", request.getUsername());
                    return ResponseEntity.ok(ApiResponse.success("Login exitoso", authResponse));
                })
                .doOnError(error -> logger.error("Error en login: {}", error.getMessage()));
    }

    /**
     * Endpoint para obtener perfil del usuario autenticado
     */
    @GetMapping("/profile")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> getProfile() {
        logger.info("GET /api/auth/profile - Obteniendo perfil del usuario");

        return ReactiveSecurityContextHolder.getContext()
                .map(securityContext -> securityContext.getAuthentication())
                .cast(Authentication.class)
                .map(Authentication::getName)
                .flatMap(username -> {
                    logger.debug("Obteniendo perfil para usuario: {}", username);
                    return authService.getProfile(username);
                })
                .map(authResponse -> {
                    logger.info("Perfil obtenido exitosamente");
                    return ResponseEntity.ok(ApiResponse.success("Perfil obtenido exitosamente", authResponse));
                })
                .doOnError(error -> logger.error("Error obteniendo perfil: {}", error.getMessage()));
    }

    /**
     * Endpoint para renovar token
     */
    @PostMapping("/refresh")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> refreshToken(@RequestBody String refreshToken) {
        logger.info("POST /api/auth/refresh - Renovando token");

        return authService.refreshToken(refreshToken)
                .map(authResponse -> {
                    logger.info("Token renovado exitosamente");
                    return ResponseEntity.ok(ApiResponse.success("Token renovado exitosamente", authResponse));
                })
                .doOnError(error -> logger.error("Error renovando token: {}", error.getMessage()));
    }

    /**
     * Endpoint para verificar estado del servidor
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<ApiResponse<Void>>> health() {
        return Mono.just(ResponseEntity.ok(ApiResponse.success("Servidor funcionando correctamente")));
    }

    /**
     * Endpoint de prueba - Solo para verificar que la API funciona
     */
    @GetMapping("/test")
    public Mono<ResponseEntity<ApiResponse<Void>>> test() {
        logger.info("GET /api/auth/test - Endpoint de prueba");
        return Mono.just(ResponseEntity.ok(ApiResponse.success("API JWT Auth funcionando correctamente")));
    }
}