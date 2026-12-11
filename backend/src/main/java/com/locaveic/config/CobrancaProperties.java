package com.locaveic.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Parâmetros das cobranças automáticas por divergência (RN-08).
 * Valor zero desativa a cobrança correspondente: a divergência continua sendo apontada, mas sem valor.
 */
@ConfigurationProperties(prefix = "locaveic.cobranca")
public record CobrancaProperties(int franquiaKmPorDiaria, BigDecimal valorKmExcedente, BigDecimal valorQuartoTanque) {
}
