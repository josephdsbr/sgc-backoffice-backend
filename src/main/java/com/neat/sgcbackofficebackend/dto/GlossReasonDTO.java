package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.GlossScope;

import java.util.UUID;

public record GlossReasonDTO(
        UUID id,
        String code,
        String name,
        String description,
        GlossScope scope,
        Boolean active
) {}
