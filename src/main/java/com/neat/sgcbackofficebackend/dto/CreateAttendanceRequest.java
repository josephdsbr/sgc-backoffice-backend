package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateAttendanceRequest(
        @NotNull UUID beneficiaryId,
        @NotNull UUID professionalId,
        @NotNull UUID companyId,
        UUID injunctionId,
        String locationDescription,
        String observation,
        GeoPayload geo
) {}
