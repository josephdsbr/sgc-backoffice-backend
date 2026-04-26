package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.GlossReasonDTO;
import com.neat.sgcbackofficebackend.entity.GlossStage;
import com.neat.sgcbackofficebackend.service.GlossReasonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/gloss-reasons")
@Tag(name = "Gloss reasons", description = "Motivos de glosa")
public class GlossReasonController {

    private final GlossReasonService glossReasonService;

    public GlossReasonController(GlossReasonService glossReasonService) {
        this.glossReasonService = glossReasonService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Listar motivos ativos por estágio")
    public ResponseEntity<List<GlossReasonDTO>> list(
            @Parameter(description = "START ou FINAL") @RequestParam GlossStage stage) {
        return ResponseEntity.ok(glossReasonService.listActiveForStage(stage));
    }
}
