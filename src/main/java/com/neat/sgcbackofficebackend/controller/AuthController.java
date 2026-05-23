package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.ChangePasswordRequest;
import com.neat.sgcbackofficebackend.dto.LoginRequest;
import com.neat.sgcbackofficebackend.dto.LoginResponse;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Autenticação")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login",
            description = "Autentica com companyId, login e senha. O JWT inclui claims role (legado) e permissions (string[], união dos grupos ativos do usuário) para o menu do front."
    )
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(
                request.companyId(),
                request.login(),
                request.password()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Trocar senha", description = "Usuário autenticado altera a própria senha informando a senha atual")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(SecurityUtils.requireCurrentUser(), request);
        return ResponseEntity.noContent().build();
    }
}
