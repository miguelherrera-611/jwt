package com.auth.jwtauthreactiveapi.repository;

import com.auth.jwtauthreactiveapi.entity.User;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends R2dbcRepository<User, Long> {

    // Métodos básicos de búsqueda
    Mono<User> findByUsername(String username);

    Mono<User> findByEmail(String email);

    Mono<Boolean> existsByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    Flux<User> findByIsActive(Boolean isActive);

    Flux<User> findByRoleId(Long roleId);

    // Buscar usuario activo por username
    @Query("SELECT * FROM users WHERE username = :username AND is_active = true")
    Mono<User> findActiveUserByUsername(@Param("username") String username);

    // Buscar usuario activo por email
    @Query("SELECT * FROM users WHERE email = :email AND is_active = true")
    Mono<User> findActiveUserByEmail(@Param("email") String email);

    // Obtener todos los usuarios activos
    @Query("SELECT * FROM users WHERE is_active = true ORDER BY created_at DESC")
    Flux<User> findAllActiveUsers();

    // Actualizar rol de usuario
    @Modifying
    @Query("UPDATE users SET role_id = :roleId, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
    Mono<Integer> updateUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    // Actualizar estado de usuario (activo/inactivo)
    @Modifying
    @Query("UPDATE users SET is_active = :isActive, updated_at = CURRENT_TIMESTAMP WHERE id = :userId")
    Mono<Integer> updateUserStatus(@Param("userId") Long userId, @Param("isActive") Boolean isActive);

    // Contar usuarios activos por rol
    @Query("SELECT COUNT(*) FROM users WHERE role_id = :roleId AND is_active = true")
    Mono<Long> countActiveUsersByRole(@Param("roleId") Long roleId);

    // Buscar usuarios por patrón en username o email
    @Query("SELECT * FROM users WHERE (username LIKE CONCAT('%', :pattern, '%') OR email LIKE CONCAT('%', :pattern, '%')) AND is_active = true ORDER BY username")
    Flux<User> findUsersByPattern(@Param("pattern") String pattern);

    // Buscar usuarios por rango de fechas
    @Query("SELECT * FROM users WHERE created_at BETWEEN :startDate AND :endDate ORDER BY created_at DESC")
    Flux<User> findUsersByDateRange(@Param("startDate") java.time.LocalDateTime startDate,
                                    @Param("endDate") java.time.LocalDateTime endDate);
}