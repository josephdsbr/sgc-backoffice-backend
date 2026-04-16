package com.neat.sgcbackofficebackend.dto;

import java.time.Instant;

public record LoginResponse(
        String token,
        String type,
        Instant expiresAt,
        LoginUserDTO user,
        LoginCompanyDTO company
) {}
