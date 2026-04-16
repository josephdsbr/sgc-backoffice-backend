package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record EmergencyProcedureDTO(
        UUID id,
        String procedureName,
        String notes,
        Instant createdAt
) {}
