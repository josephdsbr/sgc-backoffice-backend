package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.CreateUserRequest;
import com.neat.sgcbackofficebackend.dto.UpdateUserPermissionsRequest;
import com.neat.sgcbackofficebackend.dto.UpdateUserRequest;
import com.neat.sgcbackofficebackend.dto.UserDTO;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.UserService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Usuários do backoffice e vínculo com grupos de acesso")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Listar usuários", description = "Retorna lista paginada de usuários (sem senha)")
    public ResponseEntity<Page<UserDTO>> list(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Buscar por ID", description = "Retorna um usuário pelo identificador, incluindo groupIds")
    public ResponseEntity<UserDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Cadastrar usuário (operador)", description = "Cria usuário com role legado e grupos RBAC (groupIds)")
    public ResponseEntity<UserDTO> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
    }

    @PostMapping("/admin")
    @Operation(summary = "Cadastrar usuário (administrador)", description = "OPERATOR ou permissão action.admin.create_user; escopo em empresas prestadoras")
    public ResponseEntity<UserDTO> createAsAdmin(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createAsAdmin(request, SecurityUtils.requireCurrentUser()));
    }

    @PatchMapping("/{id}/permissions")
    @Operation(summary = "Ajustar permissões do usuário", description = "Substitui groupIds do usuário. OPERATOR ou action.admin.manage_user_permissions")
    public ResponseEntity<UserDTO> updatePermissions(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserPermissionsRequest request) {
        return ResponseEntity.ok(userService.updatePermissions(id, request, SecurityUtils.requireCurrentUser()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Atualizar usuário", description = "Atualiza dados, role e grupos (groupIds substituem vínculos atuais)")
    public ResponseEntity<UserDTO> update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.update(id, request));
    }
}
