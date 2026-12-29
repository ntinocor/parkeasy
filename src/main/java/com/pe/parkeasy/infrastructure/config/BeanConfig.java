package com.pe.parkeasy.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pe.parkeasy.application.service.TicketService;
import com.pe.parkeasy.domain.model.CalculadoraTarifa;
import com.pe.parkeasy.domain.port.in.ConsultarTicketUseCase;
import com.pe.parkeasy.domain.port.out.TicketRepositoryPort;
import com.pe.parkeasy.infrastructure.adapter.out.persistence.InMemoryTicketRepository;

@Configuration
public class BeanConfig {

    @Bean
    TicketRepositoryPort ticketRepository() {
        return new InMemoryTicketRepository();
    }

    @Bean
    CalculadoraTarifa calculadoraTarifa(ParkingProperties p) {
        return new CalculadoraTarifa(p.precioHora(), p.descuentoAbonado(), p.maximoDiario());
    }

    @Bean
    ConsultarTicketUseCase consultarTicket(TicketRepositoryPort tickets, CalculadoraTarifa calculadora) {
        return new TicketService(tickets, calculadora);
    }
}
