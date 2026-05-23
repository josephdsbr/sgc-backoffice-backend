package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePrescriptionStatusRequest(
        @NotNull PrescriptionStatus status
) {}
