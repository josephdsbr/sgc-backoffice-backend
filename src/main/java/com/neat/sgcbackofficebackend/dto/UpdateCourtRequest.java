package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateCourtRequest(
        @NotNull UUID districtId,
        @NotBlank @Size(max = 255) String name,
        @Size(max = 50) String courtNumber,
        boolean active
) {}
