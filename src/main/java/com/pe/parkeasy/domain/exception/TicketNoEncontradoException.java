package com.pe.parkeasy.domain.exception;

/** El ticket pedido no existe. */
public class TicketNoEncontradoException extends RuntimeException {

    private final String id;

    public TicketNoEncontradoException(String id) {
        super("No existe el ticket " + id);
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
