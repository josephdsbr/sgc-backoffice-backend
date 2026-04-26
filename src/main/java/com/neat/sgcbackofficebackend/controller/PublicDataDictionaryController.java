package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.DataDictionaryPublicItemDTO;
import com.neat.sgcbackofficebackend.service.DataDictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/public/data-dictionary")
@Tag(name = "Public Data Dictionary", description = "Leitura pública do dicionário de dados")
public class PublicDataDictionaryController {

    private final DataDictionaryService dataDictionaryService;

    public PublicDataDictionaryController(DataDictionaryService dataDictionaryService) {
        this.dataDictionaryService = dataDictionaryService;
    }

    @GetMapping
    @Operation(summary = "Listar dicionário com fallback de locale")
    public ResponseEntity<List<DataDictionaryPublicItemDTO>> list(@RequestParam String locale) {
        return ResponseEntity.ok(dataDictionaryService.getPublicDictionary(locale));
    }
}
