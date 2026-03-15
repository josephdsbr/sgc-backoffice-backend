package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record LoginRequest(
        @NotNull(message = "companyId is required") UUID companyId,
        @NotBlank(message = "login is required") String login,
        @NotBlank(message = "password is required") String password
) {}
