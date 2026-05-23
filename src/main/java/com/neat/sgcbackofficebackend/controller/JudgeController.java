package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CreateJudgeRequest;
import com.neat.sgcbackofficebackend.dto.JudgeDTO;
import com.neat.sgcbackofficebackend.dto.UpdateJudgeRequest;
import com.neat.sgcbackofficebackend.service.JudgeService;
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
@RequestMapping("/api/judges")
@Tag(name = "Judges", description = "Cadastro de juízes")
public class JudgeController {

    private final JudgeService judgeService;

    public JudgeController(JudgeService judgeService) {
        this.judgeService = judgeService;
    }

    @GetMapping
    @Operation(summary = "Listar juízes", description = "Filtro opcional por courtId")
    public ResponseEntity<Page<JudgeDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) UUID courtId) {
        return ResponseEntity.ok(judgeService.findAll(pageable, courtId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar juiz por ID")
    public ResponseEntity<JudgeDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(judgeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar juiz")
    public ResponseEntity<JudgeDTO> create(@Valid @RequestBody CreateJudgeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(judgeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar juiz")
    public ResponseEntity<JudgeDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateJudgeRequest request) {
        return ResponseEntity.ok(judgeService.update(id, request));
    }
}
