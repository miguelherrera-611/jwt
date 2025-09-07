package com.auth.jwtauthreactiveapi.service;

import com.auth.jwtauthreactiveapi.dto.request.LoginRequest;
import com.auth.jwtauthreactiveapi.dto.request.RegisterRequest;
import com.auth.jwtauthreactiveapi.dto.response.AuthResponse;
import com.auth.jwtauthreactiveapi.entity.Role;
import com.auth.jwtauthreactiveapi.entity.User;
import com.auth.jwtauthreactiveapi.enums.RoleType;
import com.auth.jwtauthreactiveapi.exception.CustomExceptions;
import com.auth.jwtauthreactiveapi.repository.RoleRepository;
import com.auth.jwtauthreactiveapi.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registrar un nuevo usuario
     */
    public Mono<AuthResponse> register(RegisterRequest request) {
        logger.info("Iniciando registro de usuario: {}", request.getUsername());

        return validateRegisterRequest(request)
                .then(getOrCreateRole(request.getRole()))
                .flatMap(role -> createUser(request, role))
                .flatMap(this::generateAuthResponse)
                .doOnSuccess(response -> logger.info("Usuario registrado exitosamente: {}", request.getUsername()))
                .doOnError(error -> logger.error("Error en registro de usuario {}: {}", request.getUsername(), error.getMessage()));
    }

    /**
     * Iniciar sesión
     */
    public Mono<AuthResponse> login(LoginRequest request) {
        logger.info("Iniciando login para usuario: {}", request.getUsername());

        return userRepository.findActiveUserByUsername(request.getUsername())
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado o inactivo")))
                .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
                .switchIfEmpty(Mono.error(new CustomExceptions.InvalidCredentialsException("Credenciales inválidas")))
                .flatMap(this::generateAuthResponse)
                .doOnSuccess(response -> logger.info("Login exitoso para usuario: {}", request.getUsername()))
                .doOnError(error -> logger.error("Error en login para usuario {}: {}", request.getUsername(), error.getMessage()));
    }

    /**
     * Obtener perfil del usuario autenticado
     */
    public Mono<AuthResponse> getProfile(String username) {
        logger.info("Obteniendo perfil para usuario: {}", username);

        return userRepository.findActiveUserByUsername(username)
                .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                .flatMap(this::generateAuthResponse);
    }

    /**
     * Validar request de registro
     */
    private Mono<Void> validateRegisterRequest(RegisterRequest request) {
        return userRepository.existsByUsername(request.getUsername())
                .flatMap(exists -> exists ?
                        Mono.error(new CustomExceptions.UserAlreadyExistsException("El nombre de usuario ya existe")) :
                        Mono.empty())
                .then(userRepository.existsByEmail(request.getEmail()))
                .flatMap(exists -> exists ?
                        Mono.error(new CustomExceptions.UserAlreadyExistsException("El email ya está registrado")) :
                        Mono.empty())
                .then();
    }

    /**
     * Obtener o crear rol por defecto
     */
    private Mono<Role> getOrCreateRole(String roleName) {
        String roleToUse = (roleName != null && !roleName.isEmpty()) ? roleName.toUpperCase() : RoleType.USER.getName();

        return roleRepository.findByName(roleToUse)
                .switchIfEmpty(Mono.error(new CustomExceptions.RoleNotFoundException("Rol no encontrado: " + roleToUse)));
    }

    /**
     * Crear nuevo usuario
     */
    private Mono<User> createUser(RegisterRequest request, Role role) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoleId(role.getId());
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    /**
     * Generar respuesta de autenticación con JWT
     */
    private Mono<AuthResponse> generateAuthResponse(User user) {
        return roleRepository.findById(user.getRoleId())
                .map(role -> {
                    String token = jwtService.generateToken(
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            role.getName()
                    );

                    return new AuthResponse(
                            token,
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            role.getName(),
                            jwtService.getExpirationDate()
                    );
                });
    }

    /**
     * Renovar token usando refresh token
     */
    public Mono<AuthResponse> refreshToken(String refreshToken) {
        logger.info("Renovando token de acceso");

        try {
            if (!jwtService.validateToken(refreshToken) || !jwtService.isRefreshToken(refreshToken)) {
                return Mono.error(new CustomExceptions.InvalidTokenException("Token de refresh inválido"));
            }

            String username = jwtService.extractUsername(refreshToken);

            return userRepository.findActiveUserByUsername(username)
                    .switchIfEmpty(Mono.error(new CustomExceptions.UserNotFoundException("Usuario no encontrado")))
                    .flatMap(this::generateAuthResponse)
                    .doOnSuccess(response -> logger.info("Token renovado exitosamente para usuario: {}", username));

        } catch (Exception e) {
            return Mono.error(new CustomExceptions.InvalidTokenException("Error renovando token: " + e.getMessage()));
        }
    }
}