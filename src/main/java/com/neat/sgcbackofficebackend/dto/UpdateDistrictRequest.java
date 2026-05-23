package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDistrictRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(min = 2, max = 2) String stateCode,
        boolean active
) {}
