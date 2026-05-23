package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CreateDistrictRequest;
import com.neat.sgcbackofficebackend.dto.DistrictDTO;
import com.neat.sgcbackofficebackend.dto.UpdateDistrictRequest;
import com.neat.sgcbackofficebackend.service.DistrictService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/districts")
@Tag(name = "Districts", description = "Cadastro de comarcas")
public class DistrictController {

    private final DistrictService districtService;

    public DistrictController(DistrictService districtService) {
        this.districtService = districtService;
    }

    @GetMapping
    @Operation(summary = "Listar comarcas")
    public ResponseEntity<Page<DistrictDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(districtService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar comarca por ID")
    public ResponseEntity<DistrictDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(districtService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar comarca")
    public ResponseEntity<DistrictDTO> create(@Valid @RequestBody CreateDistrictRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(districtService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar comarca")
    public ResponseEntity<DistrictDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateDistrictRequest request) {
        return ResponseEntity.ok(districtService.update(id, request));
    }
}
