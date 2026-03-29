package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.ConfigIndicatorDTO;
import com.neat.sgcbackofficebackend.service.ConfigIndicatorSettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
}
