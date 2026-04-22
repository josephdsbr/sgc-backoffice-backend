package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record UpdateProcedureRequest(
        @NotBlank String code,
        @NotBlank String name,
        String description,
        @PositiveOrZero Integer expectedApplicationMinutes,
        BigDecimal value
) {}
