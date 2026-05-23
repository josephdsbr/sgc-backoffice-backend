package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ProcedureType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record UpdateProcedureRequest(
        @NotBlank String code,
        @NotNull ProcedureType type,
        @NotBlank String name,
        String description,
        @PositiveOrZero Integer expectedApplicationMinutes,
        BigDecimal value
) {}
