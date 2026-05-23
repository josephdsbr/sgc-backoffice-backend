package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CreateProcedureRequest;
import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.dto.UpdateProcedureRequest;
import com.neat.sgcbackofficebackend.entity.ProcedureType;
import com.neat.sgcbackofficebackend.service.ProcedureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/procedures")
@Tag(name = "Procedures", description = "Cadastro e consulta de procedimentos/exames (TISS/ANS)")
public class ProcedureController {

    private final ProcedureService procedureService;

    public ProcedureController(ProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @GetMapping
    @Operation(summary = "Listar procedimentos", description = "Lista paginada com filtros opcionais (trecho em código, nome e descrição; type EXAM ou PROCEDURE).")
    public ResponseEntity<Page<ProcedureDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) ProcedureType type) {
        return ResponseEntity.ok(procedureService.findAll(pageable, code, name, description, type));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Retorna um procedimento pelo identificador")
    public ResponseEntity<ProcedureDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(procedureService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar procedimento/exame", description = "Cria item no catálogo. Exclusivo para operadores.")
    public ResponseEntity<ProcedureDTO> create(@Valid @RequestBody CreateProcedureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(procedureService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar procedimento", description = "Atualiza código, tipo, nome, descrição, tempo esperado e valor. Exclusivo para operadores.")
    public ResponseEntity<ProcedureDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateProcedureRequest request) {
        return ResponseEntity.ok(procedureService.update(id, request));
    }
}
