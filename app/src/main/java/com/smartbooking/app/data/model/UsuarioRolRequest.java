package com.smartbooking.app.data.model;

/**
 * Cuerpo del PATCH /api/usuarios/{id}/ para cambiar solo el rol.
 * Tiene un único campo para no enviar is_active (un boolean primitivo
 * se serializaría siempre y desactivaría al usuario).
 */
public class UsuarioRolRequest {
    private final String rol;

    public UsuarioRolRequest(String rol) {
        this.rol = rol;
    }
}