package com.smartbooking.app.utils;

public final class ReservaValidator {

    private ReservaValidator() {
    }

    /**
     * Valida RN02 y RN03 con textos en formato AAAA-MM-DD y HH:MM.
     * @param ahora la fecha y hora actual, en formato "AAAA-MM-DD HH:MM"
     * @return el mensaje de error, o null si la reserva es válida
     */
    public static String validar(String fecha, String horaInicio, String horaFin, String ahora) {
        // RN03: la hora de fin debe ser posterior a la de inicio
        if (horaFin.compareTo(horaInicio) <= 0) {
            return "La hora de fin debe ser posterior a la de inicio.";
        }

        // RN02: no se puede reservar en el pasado
        String inicio = fecha + " " + horaInicio;
        if (inicio.compareTo(ahora) <= 0) {
            return "No se puede reservar en una fecha u horario pasados.";
        }

        return null;
    }
}