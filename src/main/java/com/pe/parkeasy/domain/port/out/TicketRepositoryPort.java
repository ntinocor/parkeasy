package com.pe.parkeasy.domain.port.out;

import java.util.Optional;

import com.pe.parkeasy.domain.model.Ticket;

public interface TicketRepositoryPort {

    Optional<Ticket> buscar(String id);
}
