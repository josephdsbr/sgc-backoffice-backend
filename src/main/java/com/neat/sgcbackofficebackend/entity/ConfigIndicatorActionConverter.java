package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ConfigIndicatorActionConverter implements AttributeConverter<ConfigIndicatorAction, String> {

    @Override
    public String convertToDatabaseColumn(ConfigIndicatorAction attribute) {
        if (attribute == null) {
            return null;
        }
        return String.valueOf(attribute.getCode());
    }

    @Override
    public ConfigIndicatorAction convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        return ConfigIndicatorAction.fromCode(dbData.charAt(0));
    }
}
