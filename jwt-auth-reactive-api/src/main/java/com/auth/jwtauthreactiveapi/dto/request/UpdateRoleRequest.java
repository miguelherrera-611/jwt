package com.auth.jwtauthreactiveapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateRoleRequest {

    @NotBlank(message = "El rol es obligatorio")
    @Pattern(regexp = "^(ADMIN|USER|MODERATOR)$", message = "El rol debe ser ADMIN, USER o MODERATOR")
    private String role;

    // Constructors
    public UpdateRoleRequest() {}

    public UpdateRoleRequest(String role) {
        this.role = role;
    }

    // Getters and Setters
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "UpdateRoleRequest{" +
                "role='" + role + '\'' +
                '}';
    }
}