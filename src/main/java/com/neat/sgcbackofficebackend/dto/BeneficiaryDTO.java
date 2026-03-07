package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record BeneficiaryDTO(
        UUID id,
        UUID planId,
        String planName,
        Boolean active,
        String cardNumber,
        LocalDate cardValidityDate,
        AddressDTO address,
        String homePhone,
        String mobilePhone,
        String rg,
        String cpf,
        String email,
        LocalDate birthDate,
        String responsibleName,
        String responsibleCpf,
        String responsibleRg,
        Instant createdAt,
        Instant updatedAt
) {}
