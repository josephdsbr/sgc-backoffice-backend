package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.Size;

public record TherapeuticGuidelineRequest(
        @Size(max = 255) String fluidType,
        @Size(max = 120) String volume,
        @Size(max = 120) String dose,
        @Size(max = 255) String medication,
        @Size(max = 60) String route,
        @Size(max = 60) String schedule
) {}
