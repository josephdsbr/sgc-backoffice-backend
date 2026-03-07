package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.service.ProcedureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/procedures")
@Tag(name = "Procedures", description = "Consulta de procedimentos (TISS/ANS)")
public class ProcedureController {

    private final ProcedureService procedureService;

    public ProcedureController(ProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @GetMapping
    @Operation(summary = "Listar procedimentos", description = "Retorna lista paginada de procedimentos")
    public ResponseEntity<Page<ProcedureDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(procedureService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Retorna um procedimento pelo identificador")
    public ResponseEntity<ProcedureDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(procedureService.getById(id));
    }
}
