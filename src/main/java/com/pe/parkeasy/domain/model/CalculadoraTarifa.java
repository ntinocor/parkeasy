package com.pe.parkeasy.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Calcula el importe de un ticket con la tarifa configurada. */
public class CalculadoraTarifa {

    private static final long MINUTOS_POR_HORA = 60;

    private final BigDecimal precioHora;
    private final BigDecimal descuentoAbonado;
    private final BigDecimal maximoDiario;

    public CalculadoraTarifa(BigDecimal precioHora, BigDecimal descuentoAbonado, BigDecimal maximoDiario) {
        this.precioHora = precioHora;
        this.descuentoAbonado = descuentoAbonado;
        this.maximoDiario = maximoDiario;
    }

    public BigDecimal calcular(long minutos, boolean abonado) {
        if (minutos <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long horasIniciadas = (minutos + MINUTOS_POR_HORA - 1) / MINUTOS_POR_HORA;
        BigDecimal importe = precioHora.multiply(BigDecimal.valueOf(horasIniciadas));

        if (abonado) {
            BigDecimal descuento = BigDecimal.ONE.subtract(descuentoAbonado);
            importe = importe.multiply(descuento);
        }

        importe = importe.min(maximoDiario);
        return importe.setScale(2, RoundingMode.HALF_UP);
    }
}
