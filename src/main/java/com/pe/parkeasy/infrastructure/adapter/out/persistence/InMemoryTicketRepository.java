package com.pe.parkeasy.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.pe.parkeasy.domain.model.Ticket;
import com.pe.parkeasy.domain.port.out.TicketRepositoryPort;

/** Tickets de prueba en memoria: se reinician al arrancar la aplicacion. */
public class InMemoryTicketRepository implements TicketRepositoryPort {

    private final Map<String, Ticket> datos = new ConcurrentHashMap<>();

    public InMemoryTicketRepository() {
        guardar(new Ticket("T-001", LocalDateTime.of(2026, 12, 10, 8, 0), LocalDateTime.of(2026, 12, 10, 9, 30), false));
        guardar(new Ticket("T-002", LocalDateTime.of(2026, 12, 10, 8, 0), LocalDateTime.of(2026, 12, 10, 18, 0), false));
        guardar(new Ticket("T-003", LocalDateTime.of(2026, 12, 10, 10, 0), LocalDateTime.of(2026, 12, 10, 11, 0), true));
    }

    @Override
    public Optional<Ticket> buscar(String id) {
        return Optional.ofNullable(datos.get(id));
    }

    private void guardar(Ticket ticket) {
        datos.put(ticket.id(), ticket);
    }
}
