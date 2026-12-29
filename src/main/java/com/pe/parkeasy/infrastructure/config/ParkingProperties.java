package com.pe.parkeasy.infrastructure.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "parking")
public record ParkingProperties(BigDecimal precioHora, BigDecimal descuentoAbonado, BigDecimal maximoDiario) {
}
