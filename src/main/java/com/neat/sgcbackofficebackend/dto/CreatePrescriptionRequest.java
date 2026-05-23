package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CreatePrescriptionRequest(
        @NotNull UUID companyId,
        @NotNull UUID beneficiaryId,
        @NotNull UUID professionalId,
        UUID attendanceId,
        PrescriptionStatus status,
        Instant issuedAt,
        String notes,
        @Valid @NotNull List<PrescriptionItemRequest> items
) {}
