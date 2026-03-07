package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.CompanyType;

import java.time.Instant;
import java.util.UUID;

public record CompanyDTO(
        UUID id,
        CompanyType companyType,
        String taxId,
        String legalName,
        String tradeName,
        String email,
        String website,
        String primaryPhone,
        String secondaryPhone,
        Boolean active,
        AddressDTO address,
        Instant createdAt,
        Instant updatedAt
) {}
