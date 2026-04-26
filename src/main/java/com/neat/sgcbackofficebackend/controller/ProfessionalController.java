package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.ProfessionalSummaryDTO;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.ProfessionalService;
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
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/professionals")
@Tag(name = "Professionals", description = "Profissionais da rede credenciada")
public class ProfessionalController {

    private final ProfessionalService professionalService;

    public ProfessionalController(ProfessionalService professionalService) {
        this.professionalService = professionalService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER', 'EMERGENCY_STAFF')")
    @Operation(summary = "Listar por empresa", description = "Prestador só consulta a própria empresa; operadora pode consultar qualquer companyId")
    public ResponseEntity<List<ProfessionalSummaryDTO>> listByCompany(
            @Parameter(description = "ID da empresa credenciada") @RequestParam UUID companyId) {
        JwtPrincipal p = SecurityUtils.requireCurrentUser();
        if (p.role() == UserRole.PROVIDER && !p.companyId().equals(companyId)) {
            throw new org.springframework.security.access.AccessDeniedException("companyId mismatch");
        }
        return ResponseEntity.ok(professionalService.listByCompany(companyId));
    }
}
