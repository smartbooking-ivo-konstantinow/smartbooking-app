package com.smartbooking.app.data.model;

import com.google.gson.annotations.SerializedName;

public class ReservaRequest {
    private String fecha;
    @SerializedName("hora_inicio")
    private String horaInicio;
    @SerializedName("hora_fin")
    private String horaFin;
    private String motivo;

    public ReservaRequest(String fecha, String horaInicio, String horaFin, String motivo) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.motivo = motivo;
    }
}