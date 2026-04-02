package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import com.neat.sgcbackofficebackend.entity.ValidationPhase;

import java.time.Instant;
import java.util.UUID;

public record AttendanceValidationEventDTO(
        UUID id,
        ValidationPhase phase,
        ConfigIndicator indicator,
        ConfigIndicatorAction outcome,
        UUID relatedAttendanceId,
        String details,
        Instant occurredAt
) {}
