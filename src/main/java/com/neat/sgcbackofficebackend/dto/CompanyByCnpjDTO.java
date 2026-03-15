package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.CompanyType;

import java.util.UUID;

/**
 * Resposta resumida ao buscar empresa por CNPJ: id, tipo, razão social e ativo.
 */
public record CompanyByCnpjDTO(
        UUID id,
        CompanyType companyType,
        String legalName,
        Boolean active
) {}
