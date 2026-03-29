package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.OperatorFinalDecision;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AttendanceDTO(
        UUID id,
        AttendanceStatus status,
        UUID beneficiaryId,
        UUID professionalId,
        UUID companyId,
        UUID injunctionId,
        String locationDescription,
        String observation,
        Instant requestedAt,
        UUID requestedByUserId,
        Instant startApprovedAt,
        Instant startGlossedAt,
        Instant startedAt,
        Instant finishedAt,
        Instant operatorFinalDecisionAt,
        OperatorFinalDecision operatorFinalDecision,
        String operatorFinalNotes,
        List<AttendanceGeoEventDTO> geoEvents,
        List<GlossReasonDTO> glossReasonsStart,
        List<GlossReasonDTO> glossReasonsFinal,
        Instant createdAt,
        Instant updatedAt
) {}
