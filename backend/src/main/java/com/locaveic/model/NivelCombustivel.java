package com.locaveic.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Nível do tanque, usado na comparação entre as vistorias. O rótulo (VAZIO, 1/4, 1/2, 3/4, CHEIO)
 * é o valor trocado na API e gravado no banco (cabe em VARCHAR(10), como no dicionário de dados).
 */
public enum NivelCombustivel {
    VAZIO("VAZIO", 0), UM_QUARTO("1/4", 1), MEIO("1/2", 2), TRES_QUARTOS("3/4", 3), CHEIO("CHEIO", 4);

    private final String rotulo;
    private final int quartos;

    NivelCombustivel(String rotulo, int quartos) {
        this.rotulo = rotulo;
        this.quartos = quartos;
    }

    @JsonValue
    public String getRotulo() {
        return rotulo;
    }

    public int getQuartos() {
        return quartos;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static NivelCombustivel deRotulo(String texto) {
        if (texto != null) {
            for (NivelCombustivel nivel : values()) {
                if (nivel.rotulo.equalsIgnoreCase(texto.trim())) {
                    return nivel;
                }
            }
        }
        throw new IllegalArgumentException("Nível de combustível inválido: " + texto);
    }
}
