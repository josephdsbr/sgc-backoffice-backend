package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.EmergencyMediaMoment;

import java.time.Instant;
import java.util.UUID;

public record EmergencyMediaDTO(
        UUID id,
        EmergencyMediaMoment momentCode,
        Instant capturedAt,
        Double latitude,
        Double longitude,
        String ipAddress,
        String contentType,
        String fileName,
        Long fileSizeBytes
) {}
