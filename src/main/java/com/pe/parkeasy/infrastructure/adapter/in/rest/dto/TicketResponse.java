package com.pe.parkeasy.infrastructure.adapter.in.rest.dto;

import java.math.BigDecimal;

import com.pe.parkeasy.domain.model.TicketDetalle;

public record TicketResponse(String id, long duracionMinutos, boolean abonado, BigDecimal importe) {

    public static TicketResponse desde(TicketDetalle detalle) {
        return new TicketResponse(detalle.id(), detalle.duracionMinutos(), detalle.abonado(), detalle.importe());
    }
}
