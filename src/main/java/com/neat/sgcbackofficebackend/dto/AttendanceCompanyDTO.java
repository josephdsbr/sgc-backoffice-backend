package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record AttendanceCompanyDTO(
        UUID id,
        String companyType,
        String cnpj,
        String legalName,
        String tradeName,
        String email,
        String primaryPhone,
        String secondaryPhone,
        boolean active,
        AddressDTO address
) {}
