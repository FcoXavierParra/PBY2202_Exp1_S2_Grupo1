package com.minimarket.security.model;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/**
 * DTO para el registro de un nuevo usuario.
 * El campo roles es opcional; si viene vacio se asigna el rol CLIENTE por defecto.
 */
public class RegisterRequest {

    @NotBlank(message = "El username es obligatorio")
    private String username;

    @NotBlank(message = "La password es obligatoria")
    private String password;

    /** Nombres de rol solicitados, p. ej. ["ROLE_CLIENTE"]. Opcional. */
    private Set<String> roles;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
