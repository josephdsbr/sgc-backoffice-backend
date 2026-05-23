package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record CreateInjunctionRequest(
        @NotBlank String injunctionNumber,
        @NotNull UUID beneficiaryId,
        LocalDate emissionDate,
        @NotNull Boolean active,
        @NotNull UUID professionalId,
        @NotNull UUID procedureId,
        UUID districtId,
        UUID courtId,
        UUID judgeId,
        String injunctionText,
        Integer sessionQuantity,
        String frequencyDetermined
) {}
