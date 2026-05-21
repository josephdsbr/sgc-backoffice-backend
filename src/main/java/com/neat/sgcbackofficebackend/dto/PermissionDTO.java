package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record PermissionDTO(
        UUID id,
        String code,
        String description,
        String module,
        boolean active
) {}
