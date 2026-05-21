package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.AttendanceType;
import com.neat.sgcbackofficebackend.entity.OperatorFinalDecision;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AttendanceDTO(
        UUID id,
        AttendanceStatus status,
        AttendanceType attendanceType,
        UUID beneficiaryId,
        String beneficiaryName,
        String beneficiaryCardNumber,
        String beneficiaryCpf,
        UUID professionalId,
        UUID companyId,
        AttendanceProfessionalDTO professional,
        AttendanceCompanyDTO company,
        UUID injunctionId,
        String injunctionDescription,
        String locationDescription,
        String observation,
        boolean hasCompanion,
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
        List<AttendanceValidationEventDTO> validationEvents,
        List<AttendancePhotoDTO> photos,
        Instant createdAt,
        Instant updatedAt
) {}
