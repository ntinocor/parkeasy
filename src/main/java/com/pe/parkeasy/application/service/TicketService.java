package com.pe.parkeasy.application.service;

import java.math.BigDecimal;
import java.util.logging.Logger;

import com.pe.parkeasy.domain.exception.TicketNoEncontradoException;
import com.pe.parkeasy.domain.model.CalculadoraTarifa;
import com.pe.parkeasy.domain.model.Ticket;
import com.pe.parkeasy.domain.model.TicketDetalle;
import com.pe.parkeasy.domain.port.in.ConsultarTicketUseCase;
import com.pe.parkeasy.domain.port.out.TicketRepositoryPort;

public class TicketService implements ConsultarTicketUseCase {

    private static final Logger LOG = Logger.getLogger(TicketService.class.getName());

    private final TicketRepositoryPort tickets;
    private final CalculadoraTarifa calculadora;

    public TicketService(TicketRepositoryPort tickets, CalculadoraTarifa calculadora) {
        this.tickets = tickets;
        this.calculadora = calculadora;
    }

    @Override
    public TicketDetalle consultar(String id) {
        Ticket ticket = tickets.buscar(id).orElseThrow(() -> new TicketNoEncontradoException(id));
        BigDecimal importe = calculadora.calcular(ticket.duracionMinutos(), ticket.abonado());
        LOG.info(() -> "ticket consultado id=" + id + " importe=" + importe);
        return new TicketDetalle(ticket.id(), ticket.duracionMinutos(), ticket.abonado(), importe);
    }
}
