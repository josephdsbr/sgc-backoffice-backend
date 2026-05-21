package com.neat.sgcbackofficebackend.controller;

import com.neat.sgcbackofficebackend.dto.AttendanceDTO;
import com.neat.sgcbackofficebackend.dto.AttendancePhotoContent;
import com.neat.sgcbackofficebackend.dto.AttendancePhotoDTO;
import com.neat.sgcbackofficebackend.dto.ConfirmFinalRequest;
import com.neat.sgcbackofficebackend.dto.CreateAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.FinishAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.GlossAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.StartAttendanceRequest;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.AttendanceType;
import com.neat.sgcbackofficebackend.entity.PhotoMoment;
import com.neat.sgcbackofficebackend.entity.PhotoSubject;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import com.neat.sgcbackofficebackend.service.AttendanceService;
import com.neat.sgcbackofficebackend.util.HttpClientIp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/attendances")
@Tag(name = "Attendances", description = "Fluxo de atendimento")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Solicitar atendimento")
    public ResponseEntity<AttendanceDTO> create(
            @Valid @RequestBody CreateAttendanceRequest request,
            HttpServletRequest httpRequest) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        AttendanceDTO dto = attendanceService.create(request, principal, HttpClientIp.resolve(httpRequest));
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Listar atendimentos", description = "Filtros opcionais por id, beneficiário, procedimento (via liminar), attendanceType, intervalo de requestedAt e status. Operadora vê todas as empresas; prestador só a própria.")
    public ResponseEntity<Page<AttendanceDTO>> list(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(required = false) AttendanceStatus status,
            @RequestParam(required = false) AttendanceType attendanceType,
            @RequestParam(required = false) UUID id,
            @RequestParam(required = false) UUID beneficiaryId,
            @RequestParam(required = false) UUID procedureId,
            @RequestParam(required = false) Instant requestedFrom,
            @RequestParam(required = false) Instant requestedTo,
            @RequestHeader(value = "X-Company-Id", required = false) UUID companyIdHeader) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.list(
                pageable,
                status,
                attendanceType,
                principal,
                companyIdHeader,
                id,
                beneficiaryId,
                procedureId,
                requestedFrom,
                requestedTo
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Obter atendimento por ID")
    public ResponseEntity<AttendanceDTO> getById(@PathVariable UUID id) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.getById(id, principal));
    }

    @GetMapping("/{id}/photos/{photoId}")
    @PreAuthorize("hasAnyRole('OPERATOR','PROVIDER')")
    @Operation(summary = "Download da imagem (corpo binário)")
    public ResponseEntity<byte[]> getPhoto(@PathVariable UUID id, @PathVariable UUID photoId) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        AttendancePhotoContent content = attendanceService.getPhotoContent(id, photoId, principal);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        try {
            mediaType = MediaType.parseMediaType(content.contentType());
        } catch (IllegalArgumentException ignored) {
            // mantém application/octet-stream
        }
        return ResponseEntity.ok().contentType(mediaType).body(content.data());
    }

    @PostMapping("/{id}/approve-start")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Aprovar início do atendimento")
    public ResponseEntity<AttendanceDTO> approveStart(@PathVariable UUID id) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.approveStart(id, principal));
    }

    @PostMapping("/{id}/gloss-start")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Glosar início do atendimento")
    public ResponseEntity<AttendanceDTO> glossStart(
            @PathVariable UUID id,
            @Valid @RequestBody GlossAttendanceRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.glossStart(id, request, principal));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Iniciar atendimento")
    public ResponseEntity<AttendanceDTO> start(
            @PathVariable UUID id,
            @RequestBody(required = false) StartAttendanceRequest request,
            HttpServletRequest httpRequest) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        StartAttendanceRequest body = request != null ? request : new StartAttendanceRequest(null, null, null);
        return ResponseEntity.ok(attendanceService.start(id, body, principal, HttpClientIp.resolve(httpRequest)));
    }

    @PostMapping("/{id}/finish")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Finalizar atendimento")
    public ResponseEntity<AttendanceDTO> finish(
            @PathVariable UUID id,
            @RequestBody(required = false) FinishAttendanceRequest request,
            HttpServletRequest httpRequest) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        FinishAttendanceRequest body = request != null ? request : new FinishAttendanceRequest(null, null);
        return ResponseEntity.ok(attendanceService.finish(id, body, principal, HttpClientIp.resolve(httpRequest)));
    }

    @PostMapping("/{id}/confirm-final")
    @PreAuthorize("hasRole('OPERATOR')")
    @Operation(summary = "Confirmar análise final")
    public ResponseEntity<AttendanceDTO> confirmFinal(
            @PathVariable UUID id,
            @RequestBody(required = false) ConfirmFinalRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.confirmFinal(id, request, principal));
    }

    @PostMapping("/{id}/gloss-final")
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Glosa financeira final")
    public ResponseEntity<AttendanceDTO> glossFinal(
            @PathVariable UUID id,
            @Valid @RequestBody GlossAttendanceRequest request) {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(attendanceService.glossFinal(id, request, principal));
    }

    @PostMapping(value = "/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Upload de foto do atendimento")
    public ResponseEntity<AttendancePhotoDTO> uploadPhoto(
            @PathVariable UUID id,
            @RequestParam PhotoSubject subject,
            @RequestParam PhotoMoment moment,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestPart("file") MultipartFile file,
            HttpServletRequest httpRequest) throws IOException {
        JwtPrincipal principal = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.addPhoto(
                        id, subject, moment, latitude, longitude, file, principal, HttpClientIp.resolve(httpRequest)));
    }
}
