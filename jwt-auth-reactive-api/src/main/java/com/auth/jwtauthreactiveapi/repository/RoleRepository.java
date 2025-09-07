package com.auth.jwtauthreactiveapi.repository;

import com.auth.jwtauthreactiveapi.entity.Role;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RoleRepository extends R2dbcRepository<Role, Long> {

    // Búsqueda básica
    Mono<Role> findByName(String name);

    Mono<Boolean> existsByName(String name);

    // Obtener todos los roles ordenados por nombre
    @Query("SELECT * FROM roles ORDER BY name")
    Flux<Role> findAllOrderByName();

    // Obtener rol por ID con verificación de existencia
    @Query("SELECT * FROM roles WHERE id = :id")
    Mono<Role> findRoleById(@Param("id") Long id);

    // Buscar roles por patrón en nombre o descripción
    @Query("SELECT * FROM roles " +
            "WHERE name LIKE CONCAT('%', :pattern, '%') " +
            "OR description LIKE CONCAT('%', :pattern, '%') " +
            "ORDER BY name")
    Flux<Role> findRolesByPattern(@Param("pattern") String pattern);

    // Verificar si un rol está siendo usado por algún usuario
    @Query("SELECT COUNT(*) > 0 FROM users WHERE role_id = :roleId")
    Mono<Boolean> isRoleInUse(@Param("roleId") Long roleId);

    // Obtener estadísticas de roles
    @Query("SELECT r.id, r.name, r.description, r.created_at, " +
            "COUNT(u.id) as user_count " +
            "FROM roles r " +
            "LEFT JOIN users u ON r.id = u.role_id AND u.is_active = true " +
            "GROUP BY r.id, r.name, r.description, r.created_at " +
            "ORDER BY user_count DESC")
    @org.springframework.data.r2dbc.repository.Modifying
    Flux<Role> findRolesWithUserCount();
}
