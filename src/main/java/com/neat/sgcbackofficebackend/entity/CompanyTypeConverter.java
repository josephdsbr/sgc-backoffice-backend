package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CompanyTypeConverter implements AttributeConverter<CompanyType, String> {

    @Override
    public String convertToDatabaseColumn(CompanyType attribute) {
        if (attribute == null) {
            return null;
        }
        return String.valueOf(attribute.getCode());
    }

    @Override
    public CompanyType convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        return CompanyType.fromCode(dbData.charAt(0));
    }
}
