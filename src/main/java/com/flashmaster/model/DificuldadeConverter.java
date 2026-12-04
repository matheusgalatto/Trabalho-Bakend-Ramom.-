package com.flashmaster.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DificuldadeConverter implements AttributeConverter<Dificuldade, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Dificuldade d) { return d == null ? null : d.getCodigo(); }

    @Override
    public Dificuldade convertToEntityAttribute(Integer codigo) { return codigo == null ? null : Dificuldade.fromCodigo(codigo); }
}
