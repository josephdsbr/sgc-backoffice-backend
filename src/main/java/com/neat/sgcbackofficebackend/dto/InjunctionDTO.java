package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record InjunctionDTO(
        UUID id,
        String injunctionNumber,
        UUID beneficiaryId,
        String beneficiaryCardNumber,
        LocalDate emissionDate,
        Boolean active,
        UUID professionalId,
        String professionalName,
        UUID procedureId,
        String procedureCode,
        String procedureName,
        UUID districtId,
        String districtName,
        UUID courtId,
        String courtName,
        UUID judgeId,
        String judgeName,
        String injunctionText,
        Integer sessionQuantity,
        String frequencyDetermined,
        Instant createdAt,
        Instant updatedAt
) {}
