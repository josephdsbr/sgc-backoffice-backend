package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.EmergencyAuditAction;

import java.time.Instant;
import java.util.UUID;

public record EmergencyAuditEventDTO(
        UUID id,
        UUID userId,
        String userName,
        EmergencyAuditAction action,
        String summary,
        String ipAddress,
        String userAgent,
        Instant occurredAt
) {}
