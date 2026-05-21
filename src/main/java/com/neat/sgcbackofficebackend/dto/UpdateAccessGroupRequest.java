package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateAccessGroupRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Boolean operator,
        @NotNull Boolean active,
        List<String> permissionCodes
) {}
