package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record EmergencyTherapeuticGuidelineDTO(
        UUID id,
        String fluidType,
        String volume,
        String dose,
        String medication,
        String route,
        String schedule,
        Instant createdAt
) {}
