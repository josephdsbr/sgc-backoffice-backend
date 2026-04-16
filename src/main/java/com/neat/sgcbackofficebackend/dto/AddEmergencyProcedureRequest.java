package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddEmergencyProcedureRequest(
        @NotBlank @Size(max = 120) String procedureName,
        String notes
) {}
