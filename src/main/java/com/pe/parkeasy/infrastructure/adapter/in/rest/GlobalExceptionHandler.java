package com.pe.parkeasy.infrastructure.adapter.in.rest;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.pe.parkeasy.domain.exception.TicketNoEncontradoException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TicketNoEncontradoException.class)
    public ProblemDetail manejarTicketNoEncontrado(TicketNoEncontradoException excepcion) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                excepcion.getMessage());
        problem.setTitle("Ticket no encontrado");
        problem.setInstance(URI.create("/api/tickets/" + excepcion.getId()));
        return problem;
    }
}
