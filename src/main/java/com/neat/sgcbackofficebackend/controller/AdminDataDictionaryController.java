package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.DataDictionaryDefinitionDTO;
import com.neat.sgcbackofficebackend.dto.DataDictionaryTranslationDTO;
import com.neat.sgcbackofficebackend.dto.UpsertDataDictionaryTranslationRequest;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.DataDictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/admin/data-dictionary")
@Tag(name = "Admin Data Dictionary", description = "Administração do dicionário de dados")
public class AdminDataDictionaryController {

    private final DataDictionaryService dataDictionaryService;

    public AdminDataDictionaryController(DataDictionaryService dataDictionaryService) {
        this.dataDictionaryService = dataDictionaryService;
    }

    @GetMapping("/definitions")
    @Operation(summary = "Listar definições com traduções")
    public ResponseEntity<List<DataDictionaryDefinitionDTO>> getDefinitions() {
        return ResponseEntity.ok(dataDictionaryService.getDefinitions());
    }

    @GetMapping("/translations")
    @Operation(summary = "Listar traduções por definição")
    public ResponseEntity<List<DataDictionaryTranslationDTO>> getTranslations(@RequestParam UUID definitionId) {
        return ResponseEntity.ok(dataDictionaryService.getTranslations(definitionId));
    }

    @PutMapping("/definitions/{key}/locales/{locale}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Criar ou atualizar tradução por key+locale")
    public ResponseEntity<DataDictionaryTranslationDTO> upsertTranslation(
            @PathVariable String key,
            @PathVariable String locale,
            @Valid @RequestBody UpsertDataDictionaryTranslationRequest request
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(dataDictionaryService.upsertTranslation(key, locale, request, principal));
    }
}
