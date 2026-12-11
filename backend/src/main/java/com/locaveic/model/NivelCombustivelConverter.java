package com.locaveic.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Grava o rótulo do nível de combustível (1/4, 1/2...) em vez do nome da constante. */
@Converter(autoApply = true)
public class NivelCombustivelConverter implements AttributeConverter<NivelCombustivel, String> {

    @Override
    public String convertToDatabaseColumn(NivelCombustivel nivel) {
        return nivel == null ? null : nivel.getRotulo();
    }

    @Override
    public NivelCombustivel convertToEntityAttribute(String rotulo) {
        return rotulo == null ? null : NivelCombustivel.deRotulo(rotulo);
    }
}
