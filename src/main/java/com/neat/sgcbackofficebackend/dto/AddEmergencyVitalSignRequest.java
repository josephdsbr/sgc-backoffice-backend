package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record AddEmergencyVitalSignRequest(
        Instant measuredAt,
        @Size(max = 20) String momentLabel,
        @Size(max = 20) String bloodPressure,
        @Min(0) Integer heartRate,
        @Min(0) Integer respiratoryRate,
        @Min(0) @Max(100) Double oxygenSaturation,
        Double axillaryTemperature,
        @Min(0) Integer glycemia,
        @Min(0) @Max(10) Integer apgar
) {}
