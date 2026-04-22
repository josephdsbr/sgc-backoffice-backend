package com.neat.sgcbackofficebackend.dto;

import java.util.UUID;

public record AttendanceProfessionalDTO(
        UUID id,
        String name,
        String cpf,
        String phone,
        String crm,
        String email
) {}
