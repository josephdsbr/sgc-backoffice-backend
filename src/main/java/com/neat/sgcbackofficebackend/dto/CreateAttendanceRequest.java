package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateAttendanceRequest(
        @NotNull UUID beneficiaryId,
        @NotNull UUID professionalId,
        @NotNull UUID companyId,
        UUID injunctionId,
        /** Se o paciente possui acompanhante neste atendimento (afeta obrigatoriedade de biometria do acompanhante no início). */
        @NotNull Boolean hasCompanion,
        String locationDescription,
        String observation,
        GeoPayload geo
) {}
