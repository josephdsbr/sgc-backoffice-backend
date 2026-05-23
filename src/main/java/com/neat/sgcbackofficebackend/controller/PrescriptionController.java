package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CreatePrescriptionRequest;
import com.neat.sgcbackofficebackend.dto.PrescriptionDTO;
import com.neat.sgcbackofficebackend.dto.UpdatePrescriptionRequest;
import com.neat.sgcbackofficebackend.dto.UpdatePrescriptionStatusRequest;
import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.PrescriptionService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/prescriptions")
@Tag(name = "Prescriptions", description = "Prescrições médicas (vínculo opcional com atendimento)")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Listar prescrições")
    public ResponseEntity<Page<PrescriptionDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) UUID companyId,
            @RequestParam(required = false) UUID beneficiaryId,
            @RequestParam(required = false) UUID attendanceId,
            @RequestParam(required = false) PrescriptionStatus status,
            @RequestParam(required = false) Instant issuedFrom,
            @RequestParam(required = false) Instant issuedTo) {
        return ResponseEntity.ok(prescriptionService.findAll(
                pageable, companyId, beneficiaryId, attendanceId, status, issuedFrom, issuedTo,
                SecurityUtils.requireCurrentUser()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Buscar prescrição por ID")
    public ResponseEntity<PrescriptionDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(prescriptionService.getById(id, SecurityUtils.requireCurrentUser()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Cadastrar prescrição")
    public ResponseEntity<PrescriptionDTO> create(@Valid @RequestBody CreatePrescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(prescriptionService.create(request, SecurityUtils.requireCurrentUser()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Atualizar prescrição")
    public ResponseEntity<PrescriptionDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdatePrescriptionRequest request) {
        return ResponseEntity.ok(prescriptionService.update(id, request, SecurityUtils.requireCurrentUser()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Atualizar status da prescrição")
    public ResponseEntity<PrescriptionDTO> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePrescriptionStatusRequest request) {
        return ResponseEntity.ok(prescriptionService.updateStatus(id, request, SecurityUtils.requireCurrentUser()));
    }
}
