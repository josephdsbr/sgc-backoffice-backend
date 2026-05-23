package com.neat.sgcbackofficebackend.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record UpdateUserPermissionsRequest(
        @NotNull List<UUID> groupIds
) {}
