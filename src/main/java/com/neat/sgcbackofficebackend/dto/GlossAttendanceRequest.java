package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record GlossAttendanceRequest(
        @NotEmpty List<UUID> reasonIds,
        String notes
) {}
