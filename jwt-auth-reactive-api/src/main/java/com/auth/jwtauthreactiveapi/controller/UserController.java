package com.auth.jwtauthreactiveapi.controller;

import com.auth.jwtauthreactiveapi.dto.request.UpdateRoleRequest;
import com.auth.jwtauthreactiveapi.dto.response.ApiResponse;
import com.auth.jwtauthreactiveapi.dto.response.UserResponse;
import com.auth.jwtauthreactiveapi.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    /**
     * Obtener todos los usuarios (Solo ADMIN)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<List<UserResponse>>>> getAllUsers() {
        logger.info("GET /api/users - Obteniendo todos los usuarios");

        return userService.getAllUsers()
                .collectList()
                .map(users -> {
                    logger.info("Se obtuvieron {} usuarios", users.size());
                    return ResponseEntity.ok(ApiResponse.success("Usuarios obtenidos exitosamente", users));
                })
                .doOnError(error -> logger.error("Error obteniendo usuarios: {}", error.getMessage()));
    }

    /**
     * Obtener usuario por ID (Solo ADMIN)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> getUserById(@PathVariable Long id) {
        logger.info("GET /api/users/{} - Obteniendo usuario por ID", id);

        return userService.getUserById(id)
                .map(user -> {
                    logger.info("Usuario obtenido exitosamente: {}", user.getUsername());
                    return ResponseEntity.ok(ApiResponse.success("Usuario encontrado", user));
                })
                .doOnError(error -> logger.error("Error obteniendo usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Buscar usuarios por patrón (Solo ADMIN)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<List<UserResponse>>>> searchUsers(@RequestParam String pattern) {
        logger.info("GET /api/users/search?pattern={} - Buscando usuarios", pattern);

        return userService.searchUsers(pattern)
                .collectList()
                .map(users -> {
                    logger.info("Se encontraron {} usuarios con patrón: {}", users.size(), pattern);
                    return ResponseEntity.ok(ApiResponse.success("Búsqueda completada", users));
                })
                .doOnError(error -> logger.error("Error buscando usuarios: {}", error.getMessage()));
    }

    /**
     * Obtener usuarios por rol (Solo ADMIN)
     */
    @GetMapping("/role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<List<UserResponse>>>> getUsersByRole(@PathVariable String roleName) {
        logger.info("GET /api/users/role/{} - Obteniendo usuarios por rol", roleName);

        return userService.getUsersByRole(roleName)
                .collectList()
                .map(users -> {
                    logger.info("Se obtuvieron {} usuarios con rol: {}", users.size(), roleName);
                    return ResponseEntity.ok(ApiResponse.success("Usuarios obtenidos por rol", users));
                })
                .doOnError(error -> logger.error("Error obteniendo usuarios por rol {}: {}", roleName, error.getMessage()));
    }

    /**
     * Actualizar rol de usuario (Solo ADMIN)
     */
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {
        logger.info("PUT /api/users/{}/role - Actualizando rol a: {}", id, request.getRole());

        return userService.updateUserRole(id, request)
                .map(user -> {
                    logger.info("Rol actualizado exitosamente para usuario {}: {}", id, request.getRole());
                    return ResponseEntity.ok(ApiResponse.success("Rol actualizado exitosamente", user));
                })
                .doOnError(error -> logger.error("Error actualizando rol de usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Activar usuario (Solo ADMIN)
     */
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> activateUser(@PathVariable Long id) {
        logger.info("PUT /api/users/{}/activate - Activando usuario", id);

        return userService.updateUserStatus(id, true)
                .map(user -> {
                    logger.info("Usuario activado exitosamente: {}", id);
                    return ResponseEntity.ok(ApiResponse.success("Usuario activado exitosamente", user));
                })
                .doOnError(error -> logger.error("Error activando usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Desactivar usuario (Solo ADMIN)
     */
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> deactivateUser(@PathVariable Long id) {
        logger.info("PUT /api/users/{}/deactivate - Desactivando usuario", id);

        return userService.updateUserStatus(id, false)
                .map(user -> {
                    logger.info("Usuario desactivado exitosamente: {}", id);
                    return ResponseEntity.ok(ApiResponse.success("Usuario desactivado exitosamente", user));
                })
                .doOnError(error -> logger.error("Error desactivando usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Eliminar usuario (soft delete) (Solo ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Void>>> deleteUser(@PathVariable Long id) {
        logger.info("DELETE /api/users/{} - Eliminando usuario", id);

        return userService.deleteUser(id)
                .then(Mono.just(ResponseEntity.ok(ApiResponse.<Void>success("Usuario eliminado exitosamente"))))
                .doOnSuccess(response -> logger.info("Usuario eliminado exitosamente: {}", id))
                .doOnError(error -> logger.error("Error eliminando usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Contar usuarios por rol (Solo ADMIN)
     */
    @GetMapping("/count/role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<ApiResponse<Long>>> countUsersByRole(@PathVariable String roleName) {
        logger.info("GET /api/users/count/role/{} - Contando usuarios por rol", roleName);

        return userService.countUsersByRole(roleName)
                .map(count -> {
                    logger.info("Cantidad de usuarios con rol {}: {}", roleName, count);
                    return ResponseEntity.ok(ApiResponse.success("Conteo completado", count));
                })
                .doOnError(error -> logger.error("Error contando usuarios por rol {}: {}", roleName, error.getMessage()));
    }
}