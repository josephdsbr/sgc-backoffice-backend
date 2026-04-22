package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import jakarta.validation.constraints.NotNull;

public record UpdateConfigIndicatorRequest(
        @NotNull ConfigIndicatorAction valueCode
) {}
