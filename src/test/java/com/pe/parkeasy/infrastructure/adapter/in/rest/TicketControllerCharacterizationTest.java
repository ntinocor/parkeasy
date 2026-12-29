package com.pe.parkeasy.infrastructure.adapter.in.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.pe.parkeasy.infrastructure.config.ParkingProperties;

@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ParkingProperties parkingProperties;

    @Test
    void configuracionDeTarifasTieneLosValoresAprobados() {
        org.junit.jupiter.api.Assertions.assertEquals(0,
                new java.math.BigDecimal("2.50").compareTo(parkingProperties.precioHora()));
        org.junit.jupiter.api.Assertions.assertEquals(0,
                new java.math.BigDecimal("0.20").compareTo(parkingProperties.descuentoAbonado()));
        org.junit.jupiter.api.Assertions.assertEquals(0,
                new java.math.BigDecimal("15.00").compareTo(parkingProperties.maximoDiario()));
    }

    @Test
    void consultaExistenteMantieneContenido200() throws Exception {
        mockMvc.perform(get("/api/tickets/T-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("T-001"));
    }

    @Test
    void consultaT001DevuelveElImporteAprobado() throws Exception {
        mockMvc.perform(get("/api/tickets/T-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("T-001"))
                .andExpect(jsonPath("$.duracionMinutos").value(90))
                .andExpect(jsonPath("$.abonado").value(false))
                .andExpect(jsonPath("$.importe").value(5.00));
    }

    @Test
    void consultaT002DevuelveElImporteAprobado() throws Exception {
        mockMvc.perform(get("/api/tickets/T-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("T-002"))
                .andExpect(jsonPath("$.importe").value(15.00));
    }

    @Test
    void consultaT003DevuelveElImporteAprobado() throws Exception {
        mockMvc.perform(get("/api/tickets/T-003"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("T-003"))
                .andExpect(jsonPath("$.importe").value(2.00));
    }

    @Test
    void consultaT999DevuelveProblemDetail() throws Exception {
        mockMvc.perform(get("/api/tickets/T-999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Ticket no encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No existe el ticket T-999"))
                .andExpect(jsonPath("$.instance").value("/api/tickets/T-999"));
    }
}
