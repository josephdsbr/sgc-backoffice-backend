package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateUserRequest(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 255) String name,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotNull UUID companyId,
        @NotNull UserRole role,
        List<UUID> groupIds
) {}
