package com.auth.jwtauthreactiveapi.exception;

public class CustomExceptions {

    // Excepción base
    public static class BaseException extends RuntimeException {
        private final String code;

        public BaseException(String message, String code) {
            super(message);
            this.code = code;
        }

        public BaseException(String message, String code, Throwable cause) {
            super(message, cause);
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    // Excepciones de Usuario
    public static class UserNotFoundException extends BaseException {
        public UserNotFoundException(String message) {
            super(message, "USER_NOT_FOUND");
        }
    }

    public static class UserAlreadyExistsException extends BaseException {
        public UserAlreadyExistsException(String message) {
            super(message, "USER_ALREADY_EXISTS");
        }
    }

    public static class InvalidCredentialsException extends BaseException {
        public InvalidCredentialsException(String message) {
            super(message, "INVALID_CREDENTIALS");
        }
    }

    public static class UserInactiveException extends BaseException {
        public UserInactiveException(String message) {
            super(message, "USER_INACTIVE");
        }
    }

    // Excepciones de Roles
    public static class RoleNotFoundException extends BaseException {
        public RoleNotFoundException(String message) {
            super(message, "ROLE_NOT_FOUND");
        }
    }

    public static class RoleAlreadyExistsException extends BaseException {
        public RoleAlreadyExistsException(String message) {
            super(message, "ROLE_ALREADY_EXISTS");
        }
    }

    // Excepciones de JWT
    public static class InvalidTokenException extends BaseException {
        public InvalidTokenException(String message) {
            super(message, "INVALID_TOKEN");
        }
    }

    public static class TokenExpiredException extends BaseException {
        public TokenExpiredException(String message) {
            super(message, "TOKEN_EXPIRED");
        }
    }

    // Excepciones de Autorización
    public static class AccessDeniedException extends BaseException {
        public AccessDeniedException(String message) {
            super(message, "ACCESS_DENIED");
        }
    }

    public static class InsufficientPermissionsException extends BaseException {
        public InsufficientPermissionsException(String message) {
            super(message, "INSUFFICIENT_PERMISSIONS");
        }
    }

    // Excepciones de Validación
    public static class ValidationException extends BaseException {
        public ValidationException(String message) {
            super(message, "VALIDATION_ERROR");
        }
    }

    public static class InvalidOperationException extends BaseException {
        public InvalidOperationException(String message) {
            super(message, "INVALID_OPERATION");
        }
    }

    // Excepciones de Base de Datos
    public static class DatabaseException extends BaseException {
        public DatabaseException(String message) {
            super(message, "DATABASE_ERROR");
        }

        public DatabaseException(String message, Throwable cause) {
            super(message, "DATABASE_ERROR", cause);
        }
    }
}

