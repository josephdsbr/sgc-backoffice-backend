package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CompanyByCnpjDTO;
import com.neat.sgcbackofficebackend.dto.CompanyDTO;
import com.neat.sgcbackofficebackend.dto.CreateCompanyRequest;
import com.neat.sgcbackofficebackend.security.PermissionCodes;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.CompanyService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/companies")
@Tag(name = "Companies", description = "Consulta de empresas (operadoras e prestadoras)")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    @Operation(summary = "Listar empresas", description = "Retorna lista paginada de empresas")
    public ResponseEntity<Page<CompanyDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(companyService.findAll(pageable));
    }

    @GetMapping("/cnpj/{cnpj}")
    @Operation(summary = "Buscar por CNPJ", description = "Retorna id, tipo, razão social e ativo da empresa pelo CNPJ (14 dígitos)")
    public ResponseEntity<CompanyByCnpjDTO> getByCnpj(
            @Parameter(description = "CNPJ sem formatação (14 dígitos)") @PathVariable String cnpj) {
        return ResponseEntity.ok(companyService.getByCnpj(cnpj));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Retorna uma empresa pelo identificador")
    public ResponseEntity<CompanyDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(companyService.getById(id));
    }

    @PostMapping("/providers")
    @Operation(summary = "Cadastrar empresa prestadora/associada", description = "Requer OPERATOR ou permissão action.admin.create_provider_company")
    public ResponseEntity<CompanyDTO> createProvider(@Valid @RequestBody CreateCompanyRequest request) {
        SecurityUtils.requireOperatorOrPermission(PermissionCodes.CREATE_PROVIDER_COMPANY);
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createProviderCompany(request));
    }
}
