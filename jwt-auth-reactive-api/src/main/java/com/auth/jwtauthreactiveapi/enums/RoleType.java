package com.auth.jwtauthreactiveapi.enums;

public enum RoleType {
    ADMIN("ADMIN", "Administrador del sistema con todos los permisos"),
    USER("USER", "Usuario normal con permisos básicos"),
    MODERATOR("MODERATOR", "Moderador con permisos intermedios");

    private final String name;
    private final String description;

    RoleType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static RoleType fromString(String name) {
        for (RoleType role : RoleType.values()) {
            if (role.name.equalsIgnoreCase(name)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No role found with name: " + name);
    }

    @Override
    public String toString() {
        return this.name;
    }
}