package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PrescriptionDTO(
        UUID id,
        UUID companyId,
        String companyName,
        UUID beneficiaryId,
        String beneficiaryCardNumber,
        UUID professionalId,
        String professionalName,
        UUID attendanceId,
        PrescriptionStatus status,
        Instant issuedAt,
        String notes,
        UUID createdById,
        String createdByName,
        List<PrescriptionItemDTO> items,
        Instant createdAt,
        Instant updatedAt
) {}
