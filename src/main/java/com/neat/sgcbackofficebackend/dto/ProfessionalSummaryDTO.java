package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record ProfessionalSummaryDTO(
        UUID id,
        String name,
        String crm,
        String email,
        UUID companyId
) {}
