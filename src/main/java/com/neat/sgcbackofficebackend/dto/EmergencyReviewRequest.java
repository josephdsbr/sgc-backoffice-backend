package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;

public record EmergencyReviewRequest(
        @NotBlank String decision,
        String notes
) {}
