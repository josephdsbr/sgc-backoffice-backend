package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.ConfigIndicatorDTO;
import com.neat.sgcbackofficebackend.dto.UpdateConfigIndicatorRequest;
import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.service.ConfigIndicatorSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/config-indicators")
@Tag(name = "Config Indicators", description = "Consulta de configurações por indicador")
public class ConfigIndicatorSettingController {

    private final ConfigIndicatorSettingService service;

    public ConfigIndicatorSettingController(ConfigIndicatorSettingService service) {
        this.service = service;
    }

    @GetMapping("/active")
    @Operation(summary = "Listar indicadores ativos", description = "Retorna todos os indicadores ativos")
    public ResponseEntity<List<ConfigIndicatorDTO>> listActive() {
        return ResponseEntity.ok(service.findActive());
    }

    @PatchMapping("/{indicator}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar valor de um indicador", description = "Altera o value_code (S/N ou I/B conforme o tipo do indicador). Exclusivo para operadores.")
    public ResponseEntity<ConfigIndicatorDTO> updateValue(
            @PathVariable ConfigIndicator indicator,
            @Valid @RequestBody UpdateConfigIndicatorRequest request) {
        return ResponseEntity.ok(service.updateValue(indicator, request.valueCode()));
    }
}
