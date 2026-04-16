package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.UserRole;

import java.util.UUID;

public record LoginUserDTO(
        UUID id,
        String login,
        String name,
        String email,
        UserRole role
) {}
