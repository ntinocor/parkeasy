package com.pe.parkeasy.application.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.pe.parkeasy.domain.exception.TicketNoEncontradoException;
import com.pe.parkeasy.domain.model.CalculadoraTarifa;
import com.pe.parkeasy.domain.model.Ticket;
import com.pe.parkeasy.domain.model.TicketDetalle;

class TicketServiceTest {

    private final Ticket ticket = new Ticket("T-001", LocalDateTime.of(2026, 12, 10, 8, 0),
            LocalDateTime.of(2026, 12, 10, 9, 30), false);
    private final TicketService servicio = new TicketService(
            id -> "T-001".equals(id) ? Optional.of(ticket) : Optional.empty(),
            new CalculadoraTarifa(new BigDecimal("2.50"), new BigDecimal("0.20"), new BigDecimal("15.00")));

    @Test
    void consultaUnTicketExistente() {
        TicketDetalle detalle = servicio.consultar("T-001");
        assertEquals("T-001", detalle.id());
        assertEquals(90, detalle.duracionMinutos());
        assertEquals(false, detalle.abonado());
        assertEquals(new BigDecimal("5.00"), detalle.importe());
    }

    @Test
    void ticketInexistenteLanzaExcepcion() {
        TicketNoEncontradoException ex = assertThrows(TicketNoEncontradoException.class, () -> servicio.consultar("T-999"));
        assertEquals("No existe el ticket T-999", ex.getMessage());
    }
}
