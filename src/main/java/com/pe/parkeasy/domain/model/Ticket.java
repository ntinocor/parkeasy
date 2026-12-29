package com.pe.parkeasy.domain.model;

import java.time.Duration;
import java.time.LocalDateTime;

/** Ticket de aparcamiento: hora de entrada, hora de salida y si el cliente es abonado. */
public record Ticket(String id, LocalDateTime entrada, LocalDateTime salida, boolean abonado) {

    public Ticket {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("el id es obligatorio");
        }
        if (entrada == null || salida == null || salida.isBefore(entrada)) {
            throw new IllegalArgumentException("la salida no puede ser anterior a la entrada");
        }
    }

    public long duracionMinutos() {
        return Duration.between(entrada, salida).toMinutes();
    }
}
