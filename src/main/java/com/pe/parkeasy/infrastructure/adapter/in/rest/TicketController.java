package com.pe.parkeasy.infrastructure.adapter.in.rest;

import com.pe.parkeasy.domain.port.in.ConsultarTicketUseCase;
import com.pe.parkeasy.domain.model.TicketDetalle;
import com.pe.parkeasy.infrastructure.adapter.in.rest.dto.TicketResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final ConsultarTicketUseCase consultarTicket;

    public TicketController(ConsultarTicketUseCase consultarTicket) {
        this.consultarTicket = consultarTicket;
    }

    @GetMapping("/{id}")
    public TicketResponse consultar(@PathVariable("id") String id) {
        TicketDetalle detalle = consultarTicket.consultar(id);
        return TicketResponse.desde(detalle);
    }
}
