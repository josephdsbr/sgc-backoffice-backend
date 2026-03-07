package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;
import java.util.UUID;

public record ProcedureDTO(
        UUID id,
        String code,
        String name,
        String description,
        Instant createdAt,
        Instant updatedAt
) {}
