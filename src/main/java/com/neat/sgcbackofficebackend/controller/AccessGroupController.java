package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.AccessGroupDTO;
import com.neat.sgcbackofficebackend.dto.CreateAccessGroupRequest;
import com.neat.sgcbackofficebackend.dto.UpdateAccessGroupRequest;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.AccessGroupService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/access-groups")
@Tag(name = "Access Groups", description = "Perfis/grupos de acesso e permissões de menu")
public class AccessGroupController {

    private final AccessGroupService accessGroupService;

    public AccessGroupController(AccessGroupService accessGroupService) {
        this.accessGroupService = accessGroupService;
    }

    @GetMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Listar grupos de acesso")
    public ResponseEntity<Page<AccessGroupDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(accessGroupService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Buscar grupo por ID")
    public ResponseEntity<AccessGroupDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(accessGroupService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Criar grupo de acesso", description = "permissionCodes deve referenciar códigos do catálogo menu.*")
    public ResponseEntity<AccessGroupDTO> create(@Valid @RequestBody CreateAccessGroupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accessGroupService.create(request, SecurityUtils.requireCurrentUser()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar grupo de acesso")
    public ResponseEntity<AccessGroupDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccessGroupRequest request) {
        return ResponseEntity.ok(accessGroupService.update(id, request, SecurityUtils.requireCurrentUser()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Desativar grupo (soft delete)", description = "Define active=false e registra auditoria.")
    public ResponseEntity<AccessGroupDTO> deactivate(@PathVariable UUID id) {
        return ResponseEntity.ok(accessGroupService.deactivate(id, SecurityUtils.requireCurrentUser()));
    }
}
