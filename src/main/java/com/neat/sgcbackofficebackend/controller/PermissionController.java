package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.PermissionDTO;
import com.neat.sgcbackofficebackend.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/permissions")
@Tag(name = "Permissions", description = "Catálogo de permissões RBAC (menu.*)")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Listar catálogo de permissões", description = "Retorna códigos menu.* ativos para composição de grupos de acesso.")
    public ResponseEntity<List<PermissionDTO>> list() {
        return ResponseEntity.ok(permissionService.listCatalog());
    }
}
