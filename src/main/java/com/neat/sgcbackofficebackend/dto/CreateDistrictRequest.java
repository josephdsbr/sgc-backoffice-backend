package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDistrictRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(min = 2, max = 2) String stateCode,
        Boolean active
) {}
