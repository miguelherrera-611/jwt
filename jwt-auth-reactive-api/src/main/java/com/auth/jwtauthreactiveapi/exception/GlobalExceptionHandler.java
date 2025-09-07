package com.auth.jwtauthreactiveapi.exception;

import com.auth.jwtauthreactiveapi.dto.response.ApiResponse;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Excepciones de Usuario
    @ExceptionHandler(CustomExceptions.UserNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleUserNotFound(CustomExceptions.UserNotFoundException ex) {
        logger.error("Usuario no encontrado: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(response));
    }

    @ExceptionHandler(CustomExceptions.UserAlreadyExistsException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleUserAlreadyExists(CustomExceptions.UserAlreadyExistsException ex) {
        logger.error("Usuario ya existe: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(response));
    }

    @ExceptionHandler(CustomExceptions.InvalidCredentialsException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleInvalidCredentials(CustomExceptions.InvalidCredentialsException ex) {
        logger.error("Credenciales inválidas: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response));
    }

    @ExceptionHandler(CustomExceptions.UserInactiveException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleUserInactive(CustomExceptions.UserInactiveException ex) {
        logger.error("Usuario inactivo: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body(response));
    }

    // Excepciones de Roles
    @ExceptionHandler(CustomExceptions.RoleNotFoundException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleRoleNotFound(CustomExceptions.RoleNotFoundException ex) {
        logger.error("Rol no encontrado: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(response));
    }

    // Excepciones de JWT
    @ExceptionHandler({CustomExceptions.InvalidTokenException.class, MalformedJwtException.class, UnsupportedJwtException.class})
    public Mono<ResponseEntity<ApiResponse<Object>>> handleInvalidToken(Exception ex) {
        logger.error("Token inválido: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error("Token inválido");
        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response));
    }

    @ExceptionHandler({CustomExceptions.TokenExpiredException.class, ExpiredJwtException.class})
    public Mono<ResponseEntity<ApiResponse<Object>>> handleTokenExpired(Exception ex) {
        logger.error("Token expirado: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error("Token expirado");
        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response));
    }

    // Excepciones de Autorización
    @ExceptionHandler({CustomExceptions.AccessDeniedException.class, AccessDeniedException.class})
    public Mono<ResponseEntity<ApiResponse<Object>>> handleAccessDenied(Exception ex) {
        logger.error("Acceso denegado: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error("Acceso denegado");
        return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body(response));
    }

    @ExceptionHandler(CustomExceptions.InsufficientPermissionsException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleInsufficientPermissions(CustomExceptions.InsufficientPermissionsException ex) {
        logger.error("Permisos insuficientes: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body(response));
    }

    // Excepciones de Validación
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ApiResponse<Map<String, String>>>> handleValidationErrors(WebExchangeBindException ex) {
        logger.error("Errores de validación: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.error("Errores de validación", errors);
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    @ExceptionHandler(CustomExceptions.ValidationException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleValidation(CustomExceptions.ValidationException ex) {
        logger.error("Error de validación: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    @ExceptionHandler(CustomExceptions.InvalidOperationException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleInvalidOperation(CustomExceptions.InvalidOperationException ex) {
        logger.error("Operación inválida: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error(ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    // Excepciones de entrada
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleServerWebInputException(ServerWebInputException ex) {
        logger.error("Error en datos de entrada: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error("Datos de entrada inválidos");
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    // Excepciones de Base de Datos
    @ExceptionHandler(CustomExceptions.DatabaseException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleDatabaseException(CustomExceptions.DatabaseException ex) {
        logger.error("Error de base de datos: {}", ex.getMessage(), ex);
        ApiResponse<Object> response = ApiResponse.error("Error interno del servidor");
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response));
    }

    // Excepciones por argumentos ilegales
    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleIllegalArgument(IllegalArgumentException ex) {
        logger.error("Argumento ilegal: {}", ex.getMessage());
        ApiResponse<Object> response = ApiResponse.error("Parámetro inválido: " + ex.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response));
    }

    // Excepción genérica
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ApiResponse<Object>>> handleGenericException(Exception ex) {
        logger.error("Error no controlado: ", ex);
        ApiResponse<Object> response = ApiResponse.error("Error interno del servidor");
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response));
    }
}