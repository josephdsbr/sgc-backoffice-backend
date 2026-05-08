package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.AddEmergencyProcedureRequest;
import com.neat.sgcbackofficebackend.dto.AddEmergencyVitalSignRequest;
import com.neat.sgcbackofficebackend.dto.CreateEmergencyAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.EmergencyAttendanceDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyLookupResponse;
import com.neat.sgcbackofficebackend.dto.EmergencyMediaContent;
import com.neat.sgcbackofficebackend.entity.EmergencyMediaMoment;
import com.neat.sgcbackofficebackend.dto.EmergencyReviewRequest;
import com.neat.sgcbackofficebackend.dto.UpdateEmergencyAttendanceRequest;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendanceStatus;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.EmergencyAttendanceService;
import com.neat.sgcbackofficebackend.util.HttpClientIp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/emergency")
@Tag(name = "EmergencyAttendances", description = "Fluxo de atendimento emergencial")
public class EmergencyAttendanceController {

    private final EmergencyAttendanceService emergencyAttendanceService;

    public EmergencyAttendanceController(EmergencyAttendanceService emergencyAttendanceService) {
        this.emergencyAttendanceService = emergencyAttendanceService;
    }

    @GetMapping("/patient-lookup/by-cpf/{cpf}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Lookup por CPF para pré-preenchimento")
    public ResponseEntity<EmergencyLookupResponse> lookupByCpf(@PathVariable String cpf, HttpServletRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.lookupByCpf(
                cpf, principal, HttpClientIp.resolve(request), request.getHeader("User-Agent")));
    }

    @PostMapping("/attendances")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Criar atendimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> create(
            @Valid @RequestBody CreateEmergencyAttendanceRequest request,
            HttpServletRequest httpServletRequest
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        EmergencyAttendanceDTO dto = emergencyAttendanceService.create(
                request, principal, HttpClientIp.resolve(httpServletRequest), httpServletRequest.getHeader("User-Agent"));
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PatchMapping("/attendances/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Atualizar dados da ficha emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmergencyAttendanceRequest request,
            HttpServletRequest httpServletRequest
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.update(
                id, request, principal, HttpClientIp.resolve(httpServletRequest), httpServletRequest.getHeader("User-Agent")));
    }

    @PostMapping("/attendances/{id}/start")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Iniciar atendimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> start(@PathVariable UUID id, HttpServletRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.start(
                id, principal, HttpClientIp.resolve(request), request.getHeader("User-Agent")));
    }

    @PostMapping("/attendances/{id}/vital-signs")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Adicionar sinais vitais")
    public ResponseEntity<EmergencyAttendanceDTO> addVitalSigns(
            @PathVariable UUID id,
            @Valid @RequestBody AddEmergencyVitalSignRequest request,
            HttpServletRequest httpServletRequest
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.addVitalSign(
                id, request, principal, HttpClientIp.resolve(httpServletRequest), httpServletRequest.getHeader("User-Agent")));
    }

    @PostMapping("/attendances/{id}/procedures")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Adicionar procedimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> addProcedure(
            @PathVariable UUID id,
            @Valid @RequestBody AddEmergencyProcedureRequest request,
            HttpServletRequest httpServletRequest
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.addProcedure(
                id, request, principal, HttpClientIp.resolve(httpServletRequest), httpServletRequest.getHeader("User-Agent")));
    }

    @PostMapping("/attendances/{id}/close")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Encerrar atendimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> close(@PathVariable UUID id, HttpServletRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.close(
                id, principal, HttpClientIp.resolve(request), request.getHeader("User-Agent")));
    }

    @PostMapping("/attendances/{id}/review")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Revisar atendimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> review(
            @PathVariable UUID id,
            @Valid @RequestBody EmergencyReviewRequest request,
            HttpServletRequest httpServletRequest
    ) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.review(
                id, request, principal, HttpClientIp.resolve(httpServletRequest), httpServletRequest.getHeader("User-Agent")));
    }

    @GetMapping("/attendances")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Listar atendimentos emergenciais")
    public ResponseEntity<Page<EmergencyAttendanceDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) EmergencyAttendanceStatus status,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) String occurrenceNumber,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to
    ) {
        return ResponseEntity.ok(emergencyAttendanceService.list(pageable, status, cpf, occurrenceNumber, from, to));
    }

    @GetMapping("/attendances/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Obter atendimento emergencial por id")
    public ResponseEntity<EmergencyAttendanceDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(emergencyAttendanceService.getById(id));
    }

    @PostMapping(value = "/attendances/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Adicionar mídia (foto/vídeo) ao atendimento emergencial")
    public ResponseEntity<EmergencyAttendanceDTO> addMedia(
            @PathVariable UUID id,
            @RequestParam EmergencyMediaMoment moment,
            @RequestParam(required = false) Instant capturedAt,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestPart("file") MultipartFile file,
            HttpServletRequest request
    ) throws IOException {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(emergencyAttendanceService.addMedia(
                id, moment, capturedAt, latitude, longitude, file, principal,
                HttpClientIp.resolve(request), request.getHeader("User-Agent")));
    }

    @GetMapping("/attendances/{id}/media/{mediaId}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER','EMERGENCY_STAFF')")
    @Operation(summary = "Baixar mídia (foto/vídeo) do atendimento emergencial")
    public ResponseEntity<byte[]> getMedia(@PathVariable UUID id, @PathVariable UUID mediaId) {
        EmergencyMediaContent content = emergencyAttendanceService.getMediaContent(id, mediaId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, content.contentType())
                .body(content.data());
    }
}
