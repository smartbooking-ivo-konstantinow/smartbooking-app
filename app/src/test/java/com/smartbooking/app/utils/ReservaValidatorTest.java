package com.smartbooking.app.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ReservaValidatorTest {

    // "Ahora" fijo: así los tests dan siempre el mismo resultado, sin depender del reloj
    private static final String AHORA = "2026-12-05 09:00";

    private static final String ERROR_HORARIO = "La hora de fin debe ser posterior a la de inicio.";
    private static final String ERROR_PASADO = "No se puede reservar en una fecha u horario pasados.";

    // AUT-UNIT-06: una reserva futura con horario correcto es válida
    @Test
    public void reservaValida_devuelveNull() {
        assertNull(ReservaValidator.validar("2026-12-05", "10:00", "12:00", AHORA));
    }

    // AUT-UNIT-07: hora de fin igual a la de inicio se rechaza (valor límite de RN03)
    @Test
    public void finIgualAInicio_rechazaPorHorario() {
        assertEquals(ERROR_HORARIO, ReservaValidator.validar("2026-12-05", "10:00", "10:00", AHORA));
    }

    @Test
    public void finAnteriorAInicio_rechazaPorHorario() {
        assertEquals(ERROR_HORARIO, ReservaValidator.validar("2026-12-05", "12:00", "10:00", AHORA));
    }

    // AUT-UNIT-09: una fecha pasada se rechaza (RN02)
    @Test
    public void fechaPasada_rechazaPorPasado() {
        assertEquals(ERROR_PASADO, ReservaValidator.validar("2026-12-01", "10:00", "12:00", AHORA));
    }

    // AUT-UNIT-10: mismo día, pero en un horario que ya pasó (RN02)
    @Test
    public void mismoDiaHoraPasada_rechazaPorPasado() {
        assertEquals(ERROR_PASADO, ReservaValidator.validar("2026-12-05", "08:00", "09:30", AHORA));
    }
}