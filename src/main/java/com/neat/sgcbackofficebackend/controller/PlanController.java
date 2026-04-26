package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.PlanDTO;
import com.neat.sgcbackofficebackend.service.PlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/plans")
@Tag(name = "Plans", description = "Consulta de planos")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    @Operation(summary = "Listar planos", description = "Retorna lista paginada de planos")
    public ResponseEntity<Page<PlanDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(planService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Retorna um plano pelo identificador")
    public ResponseEntity<PlanDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(planService.getById(id));
    }
}
