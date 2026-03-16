package com.ai.agent.batch.infrastructure.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VectorConverter implements AttributeConverter<float[], float[]> {

    @Override
    public float[] convertToDatabaseColumn(float[] attribute) {
        return attribute;
    }

    @Override
    public float[] convertToEntityAttribute(float[] dbData) {
        return dbData;
    }

}
