package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.BeneficiaryDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryWithInjunctionsDTO;
import com.neat.sgcbackofficebackend.dto.CreateBeneficiaryRequest;
import com.neat.sgcbackofficebackend.service.BeneficiaryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/beneficiaries")
@Tag(name = "Beneficiaries", description = "Cadastro e consulta de beneficiários")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar beneficiário", description = "Cria beneficiário com endereço. Exclusivo para operadores.")
    public ResponseEntity<BeneficiaryDTO> create(@Valid @RequestBody CreateBeneficiaryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(beneficiaryService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar beneficiários", description = "Lista paginada com filtros opcionais (AND). CPFs aceitam pontuação; apenas dígitos são usados na busca.")
    public ResponseEntity<Page<BeneficiaryDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @Parameter(description = "CPF do beneficiário (com ou sem máscara)") @RequestParam(required = false) String cpf,
            @Parameter(description = "Trecho do nome do responsável (case-insensitive)") @RequestParam(required = false) String nome,
            @Parameter(description = "Situação: true = ativo, false = inativo no cadastro") @RequestParam(required = false) Boolean ativo,
            @Parameter(description = "Trecho do número da carteira (case-insensitive)") @RequestParam(required = false) String carteira,
            @Parameter(description = "CPF do responsável (com ou sem máscara)") @RequestParam(required = false) String responsibleCpf) {
        return ResponseEntity.ok(beneficiaryService.findAll(pageable, cpf, nome, ativo, carteira, responsibleCpf));
    }

    @GetMapping("/card/{cardNumber}")
    @Operation(summary = "Buscar por número da carteira", description = "Retorna dados do beneficiário e das liminares, se existirem")
    public ResponseEntity<BeneficiaryWithInjunctionsDTO> getByCardNumber(
            @Parameter(description = "Número da carteirinha do beneficiário") @PathVariable String cardNumber) {
        return ResponseEntity.ok(beneficiaryService.getByCardNumber(cardNumber));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Retorna um beneficiário pelo identificador")
    public ResponseEntity<BeneficiaryDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(beneficiaryService.getById(id));
    }
}
