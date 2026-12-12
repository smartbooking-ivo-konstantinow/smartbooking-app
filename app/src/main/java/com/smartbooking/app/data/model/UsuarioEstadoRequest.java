package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;

public class UsuarioEstadoRequest {
    @SerializedName("is_active")
    private boolean isActive;

    public UsuarioEstadoRequest(boolean isActive) {
        this.isActive = isActive;
    }
}