package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CourtDTO;
import com.neat.sgcbackofficebackend.dto.CreateCourtRequest;
import com.neat.sgcbackofficebackend.dto.UpdateCourtRequest;
import com.neat.sgcbackofficebackend.service.CourtService;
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
@RequestMapping("/api/courts")
@Tag(name = "Courts", description = "Cadastro de varas")
public class CourtController {

    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @GetMapping
    @Operation(summary = "Listar varas", description = "Filtro opcional por districtId")
    public ResponseEntity<Page<CourtDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) UUID districtId) {
        return ResponseEntity.ok(courtService.findAll(pageable, districtId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar vara por ID")
    public ResponseEntity<CourtDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(courtService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar vara")
    public ResponseEntity<CourtDTO> create(@Valid @RequestBody CreateCourtRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courtService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar vara")
    public ResponseEntity<CourtDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateCourtRequest request) {
        return ResponseEntity.ok(courtService.update(id, request));
    }
}
