package com.neat.sgcbackofficebackend.dto;

import java.util.List;

/**
 * Resposta da busca por número da carteira: dados do beneficiário e liminares, se houver.
 */
public record BeneficiaryWithInjunctionsDTO(
        BeneficiaryDTO beneficiary,
        List<InjunctionSummaryDTO> injunctions
) {}
