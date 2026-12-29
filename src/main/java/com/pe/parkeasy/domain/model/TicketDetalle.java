package com.pe.parkeasy.domain.model;

import java.math.BigDecimal;

/** Resultado de consultar un ticket: su duracion y el importe calculado. */
public record TicketDetalle(String id, long duracionMinutos, boolean abonado, BigDecimal importe) {
}
