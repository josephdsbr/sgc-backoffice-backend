package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record LoginCompanyDTO(
        UUID id,
        String legalName,
        String tradeName,
        String cnpj,
        String email,
        String primaryPhone,
        String secondaryPhone,
        LoginAddressDTO address
) {}
