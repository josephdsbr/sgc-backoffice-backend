package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateAccessGroupRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Boolean operator,
        Boolean active,
        List<String> permissionCodes
) {}
