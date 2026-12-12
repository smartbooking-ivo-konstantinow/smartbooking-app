package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;

public class Usuario {
    private int id;
    private String email;
    @SerializedName("first_name")
    private String firstName;
    @SerializedName("last_name")
    private String lastName;
    private String rol;
    @SerializedName("is_active")
    private boolean isActive;

    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getRol() { return rol; }
    public boolean isActive() { return isActive; }

    public boolean esAdmin() {
        return "ADMIN".equals(rol);
    }

    public String getNombreCompleto() {
        String nombre = ((firstName == null ? "" : firstName) + " "
                + (lastName == null ? "" : lastName)).trim();
        return nombre.isEmpty() ? "Sin nombre" : nombre;
    }
}