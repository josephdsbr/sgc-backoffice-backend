package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.ProcedureType;

import java.util.UUID;

public record ProcedureSummaryDTO(UUID id, String code, ProcedureType type, String name) {}
