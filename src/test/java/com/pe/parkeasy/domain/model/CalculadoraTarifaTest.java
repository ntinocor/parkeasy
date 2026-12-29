package com.pe.parkeasy.domain.model;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CalculadoraTarifaTest {

    private final CalculadoraTarifa calculadora = new CalculadoraTarifa(
            new BigDecimal("2.50"),
            new BigDecimal("0.20"),
            new BigDecimal("15.00"));

    @Test
    void noventaMinutosSinAbonoCobraDosHorasIniciadas() {
        BigDecimal importe = calculadora.calcular(90, false);
        assertEquals(new BigDecimal("5.00"), importe);
        assertEquals(2, importe.scale());
    }

    @Test
    void sesentaMinutosConAbonoAplicaDescuentoAntesDelTope() {
        assertEquals(new BigDecimal("2.00"), calculadora.calcular(60, true));
    }

    @Test
    void seiscientosMinutosSinAbonoAplicaTopeDiario() {
        assertEquals(new BigDecimal("15.00"), calculadora.calcular(600, false));
    }

    @Test
    void seiscientosMinutosConAbonoAplicaDescuentoYTopeDiario() {
        assertEquals(new BigDecimal("15.00"), calculadora.calcular(600, true));
    }

    @Test
    void ceroMinutosNoGeneraCobro() {
        assertEquals(new BigDecimal("0.00"), calculadora.calcular(0, false));
    }
}
