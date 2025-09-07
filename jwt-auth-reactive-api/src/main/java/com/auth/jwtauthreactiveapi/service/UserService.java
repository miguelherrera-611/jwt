package com.auth.jwtauthreactiveapi.service;

import com.auth.jwtauthreactiveapi.dto.request.UpdateRoleRequest;
import com.auth.jwtauthreactiveapi.dto.response.UserResponse;
import com.auth.jwtauthreactiveapi.entity.Role;
import com.auth.jwtauthreactiveapi.entity.User;
import com.auth.jwtauthreactiveapi.exception.CustomExceptions;
import com.auth.jwtauthreactiveapi.repository.RoleRepository;
import com.auth.jwtauthreactiveapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    /**
     * Obtener todos los usuarios activos
     */
    public Flux<UserResponse> getAllUsers() {
        logger.info("Obteniendo todos los usuarios activos");

        return userRepository.findAllActiveUsers()
                .flatMap(user -> mapToUserResponse(user))
                .doOnError(error -> logger.error("Error obteniendo usuarios: {}", error.getMessage()));
    }

    /**
     * Obtener usuario por ID
     */
    public Mono<UserResponse> getUserById(Long id) {
        logger.info("Obteniendo usuario por ID: {}", id);

        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .flatMap(user -> mapToUserResponse(user))
                .doOnError(error -> logger.error("Error obteniendo usuario {}: {}", id, error.getMessage()));
    }

    /**
     * Obtener usuario por username
     */
    public Mono<UserResponse> getUserByUsername(String username) {
        logger.info("Obteniendo usuario por username: {}", username);

        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .flatMap(user -> mapToUserResponse(user));
    }

    /**
     * Actualizar rol de usuario
     */
    public Mono<UserResponse> updateUserRole(Long userId, UpdateRoleRequest request) {
        logger.info("Actualizando rol de usuario {} a {}", userId, request.getRole());

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .then(roleRepository.findByName(request.getRole()))
                .switchIfEmpty(Mono.error(new CustomExceptions.RoleNotFoundException("Rol no encontrado: " + request.getRole())))
                .flatMap(role -> userRepository.updateUserRole(userId, role.getId())
                        .then(userRepository.findById(userId)))
                .flatMap(user -> mapToUserResponse(user))
                .doOnSuccess(response -> logger.info("Rol actualizado exitosamente para usuario {}", userId))
                .doOnError(error -> logger.error("Error actualizando rol de usuario {}: {}", userId, error.getMessage()));
    }

    /**
     * Activar/Desactivar usuario
     */
    public Mono<UserResponse> updateUserStatus(Long userId, Boolean isActive) {
        logger.info("Actualizando status de usuario {} a {}", userId, isActive);

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .flatMap(user -> {
                    if (user.getIsActive().equals(isActive)) {
                        return Mono.error(new CustomExceptions.InvalidOperationException(
                                "El usuario ya está " + (isActive ? "activo" : "inactivo")));
                    }
                    return userRepository.updateUserStatus(userId, isActive)
                            .then(userRepository.findById(userId));
                })
                .flatMap(user -> mapToUserResponse(user))
                .doOnSuccess(response -> logger.info("Status actualizado exitosamente para usuario {}", userId))
                .doOnError(error -> logger.error("Error actualizando status de usuario {}: {}", userId, error.getMessage()));
    }

    /**
     * Obtener usuarios por rol
     */
    public Flux<UserResponse> getUsersByRole(String roleName) {
        logger.info("Obteniendo usuarios con rol: {}", roleName);

        return roleRepository.findByName(roleName)
                .switchIfEmpty(Mono.error(new CustomExceptions.RoleNotFoundException("Rol no encontrado: " + roleName)))
                .flatMapMany(role -> userRepository.findByRoleId(role.getId()))
                .filter(user -> user.getIsActive())
                .flatMap(user -> mapToUserResponse(user));
    }

    /**
     * Buscar usuarios por patrón
     */
    public Flux<UserResponse> searchUsers(String pattern) {
        logger.info("Buscando usuarios con patrón: {}", pattern);

        if (pattern == null || pattern.trim().isEmpty()) {
            return getAllUsers();
        }

        return userRepository.findUsersByPattern(pattern.trim())
                .flatMap(user -> mapToUserResponse(user));
    }

    /**
     * Contar usuarios activos por rol
     */
    public Mono<Long> countUsersByRole(String roleName) {
        return roleRepository.findByName(roleName)
                .switchIfEmpty(Mono.error(new CustomExceptions.RoleNotFoundException("Rol no encontrado: " + roleName)))
                .flatMap(role -> userRepository.countActiveUsersByRole(role.getId()));
    }

    /**
     * Eliminar usuario (soft delete)
     */
    public Mono<Void> deleteUser(Long userId) {
        logger.info("Desactivando usuario: {}", userId);

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .flatMap(user -> {
                    if (!user.getIsActive()) {
                        return Mono.error(new CustomExceptions.InvalidOperationException("El usuario ya está desactivado"));
                    }
                    return userRepository.updateUserStatus(userId, false);
                })
                .then()
                .doOnSuccess(response -> logger.info("Usuario desactivado exitosamente: {}", userId))
                .doOnError(error -> logger.error("Error desactivando usuario {}: {}", userId, error.getMessage()));
    }

    /**
     * Verificar si el usuario puede realizar una operación (por rol)
     */
    public Mono<Boolean> hasRole(String username, String requiredRole) {
        return userRepository.findActiveUserByUsername(username)
                .flatMap(user -> roleRepository.findById(user.getRoleId()))
                .map(role -> role.getName().equals(requiredRole))
                .defaultIfEmpty(false);
    }

    /**
     * Mapear User a UserResponse
     */
    private Mono<UserResponse> mapToUserResponse(User user) {
        return roleRepository.findById(user.getRoleId())
                .map(role -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        role.getName(),
                        user.getIsActive(),
                        user.getCreatedAt(),
                        user.getUpdatedAt()
                ))
                .switchIfEmpty(Mono.just(new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        "UNKNOWN",
                        user.getIsActive(),
                        user.getCreatedAt(),
                        user.getUpdatedAt()
                )));
    }
}