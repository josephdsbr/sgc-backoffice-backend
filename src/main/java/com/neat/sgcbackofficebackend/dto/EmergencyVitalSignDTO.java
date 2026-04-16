package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record EmergencyVitalSignDTO(
        UUID id,
        Instant measuredAt,
        String momentLabel,
        String bloodPressure,
        Integer heartRate,
        Integer respiratoryRate,
        Double oxygenSaturation,
        Double axillaryTemperature,
        Integer glycemia,
        Integer apgar,
        Instant createdAt
) {}
