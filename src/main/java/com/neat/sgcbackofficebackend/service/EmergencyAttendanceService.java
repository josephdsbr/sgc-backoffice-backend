package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddEmergencyProcedureRequest;
import com.neat.sgcbackofficebackend.dto.AddEmergencyVitalSignRequest;
import com.neat.sgcbackofficebackend.dto.CreateEmergencyAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.EmergencyAttendanceDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyAuditEventDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyLookupResponse;
import com.neat.sgcbackofficebackend.dto.EmergencyMediaContent;
import com.neat.sgcbackofficebackend.dto.EmergencyMediaDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyProcedureDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyReviewRequest;
import com.neat.sgcbackofficebackend.dto.EmergencyTherapeuticGuidelineDTO;
import com.neat.sgcbackofficebackend.dto.EmergencyVitalSignDTO;
import com.neat.sgcbackofficebackend.dto.TherapeuticGuidelineRequest;
import com.neat.sgcbackofficebackend.dto.UpdateEmergencyAttendanceRequest;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendance;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendanceMedia;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendanceStatus;
import com.neat.sgcbackofficebackend.entity.EmergencyAuditAction;
import com.neat.sgcbackofficebackend.entity.EmergencyAuditEvent;
import com.neat.sgcbackofficebackend.entity.EmergencyMediaMoment;
import com.neat.sgcbackofficebackend.entity.EmergencyProcedureRecord;
import com.neat.sgcbackofficebackend.entity.EmergencyReviewDecision;
import com.neat.sgcbackofficebackend.entity.EmergencySeverity;
import com.neat.sgcbackofficebackend.entity.EmergencyTherapeuticGuideline;
import com.neat.sgcbackofficebackend.entity.EmergencyVitalSign;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyAttendanceRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyAttendanceMediaRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyAuditEventRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyProcedureRecordRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyTherapeuticGuidelineRepository;
import com.neat.sgcbackofficebackend.repository.EmergencyVitalSignRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class EmergencyAttendanceService {

    private static final Pattern NON_DIGIT = Pattern.compile("\\D");
    private static final DateTimeFormatter OCCURRENCE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final EmergencyAttendanceRepository emergencyAttendanceRepository;
    private final EmergencyAttendanceMediaRepository emergencyAttendanceMediaRepository;
    private final EmergencyVitalSignRepository emergencyVitalSignRepository;
    private final EmergencyProcedureRecordRepository emergencyProcedureRecordRepository;
    private final EmergencyTherapeuticGuidelineRepository emergencyTherapeuticGuidelineRepository;
    private final EmergencyAuditEventRepository emergencyAuditEventRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;
    private final boolean emergencyEnabled;

    public EmergencyAttendanceService(
            EmergencyAttendanceRepository emergencyAttendanceRepository,
            EmergencyAttendanceMediaRepository emergencyAttendanceMediaRepository,
            EmergencyVitalSignRepository emergencyVitalSignRepository,
            EmergencyProcedureRecordRepository emergencyProcedureRecordRepository,
            EmergencyTherapeuticGuidelineRepository emergencyTherapeuticGuidelineRepository,
            EmergencyAuditEventRepository emergencyAuditEventRepository,
            BeneficiaryRepository beneficiaryRepository,
            UserRepository userRepository,
            @Value("${feature.emergency.enabled:true}") boolean emergencyEnabled
    ) {
        this.emergencyAttendanceRepository = emergencyAttendanceRepository;
        this.emergencyAttendanceMediaRepository = emergencyAttendanceMediaRepository;
        this.emergencyVitalSignRepository = emergencyVitalSignRepository;
        this.emergencyProcedureRecordRepository = emergencyProcedureRecordRepository;
        this.emergencyTherapeuticGuidelineRepository = emergencyTherapeuticGuidelineRepository;
        this.emergencyAuditEventRepository = emergencyAuditEventRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.userRepository = userRepository;
        this.emergencyEnabled = emergencyEnabled;
    }

    @Transactional
    public EmergencyAttendanceDTO create(CreateEmergencyAttendanceRequest request, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());

        EmergencyAttendance attendance = new EmergencyAttendance();
        attendance.setOccurrenceNumber(generateOccurrenceNumber());
        attendance.setStatus(EmergencyAttendanceStatus.OPEN);
        applyCommonFields(attendance, request.occurrenceAt(), request.occurrencePlace(), request.street(),
                request.streetNumber(), request.neighborhood(), request.city(), request.nearbyReference(),
                request.patientName(), request.patientAge(), request.patientCpf(), request.patientDocument(),
                request.supportFlags(), request.teamNurse(), request.teamNursingTechnician(), request.teamDriver(),
                request.communicationAt(), request.departureAt(), request.arrivalAt(), request.departureFromSceneAt(),
                request.destinationAt(), request.returnAt(), request.samuBaseAt(), request.qtaFlags(), request.natureFlags(),
                request.antecedentFlags(), request.presumedSeverity(), request.localAssessmentFlags(),
                request.confirmedSeverity(), request.consciousnessFlags(), request.motorFunctionFlags(),
                request.skinMucosaFlags(), request.respiratoryFlags(), request.cardiovascularFlags(),
                request.chiefComplaint(), request.requesterName(), request.requesterPhone(), request.requesterRelationship(),
                request.doctorName(), request.doctorCrm(), request.regulatorName(), request.regulatorContact(),
                request.digestiveFlags(), request.urinaryFlags(), request.chiefComplaintFlags(), request.chiefComplaintDescription(),
                request.diagnosisFlags(), request.diagnosisOther(), request.interventions(), request.nursingEvolution(),
                request.hasPatientBelongings(), request.patientBelongingsDescription(),
                request.procedureRespiratoryFlags(), request.procedureVenousFlags(), request.procedureGeneralFlags(),
                request.procedureAdvancedFlags(), request.procedureVentilationFlags(), request.procedureOtherText(),
                request.destinationLabel(), request.destinationOther(), request.notes(),
                request.releasedOnScene(), request.refusedRemoval(), request.refusedCare());
        attendance.setCreatedBy(actor);
        attendance.setLastUpdatedBy(actor);
        attendance = emergencyAttendanceRepository.save(attendance);
        appendTherapeuticGuidelines(attendance, request.therapeuticGuidelines());

        saveAudit(attendance, actor, EmergencyAuditAction.CREATED, "Emergency attendance created", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional(readOnly = true)
    public EmergencyAttendanceDTO getById(UUID id) {
        assertFeatureEnabled();
        return toDto(loadAttendance(id));
    }

    @Transactional(readOnly = true)
    public Page<EmergencyAttendanceDTO> list(
            Pageable pageable,
            EmergencyAttendanceStatus status,
            String cpf,
            String occurrenceNumber,
            Instant from,
            Instant to
    ) {
        assertFeatureEnabled();
        Page<EmergencyAttendance> page;
        if (occurrenceNumber != null && !occurrenceNumber.isBlank()) {
            Optional<EmergencyAttendance> byOccurrence = emergencyAttendanceRepository.findByOccurrenceNumber(occurrenceNumber.trim());
            List<EmergencyAttendance> rows = byOccurrence.map(List::of).orElseGet(List::of);
            page = new PageImpl<>(rows, pageable, rows.size());
        } else if (cpf != null && !cpf.isBlank()) {
            page = emergencyAttendanceRepository.findByPatientCpf(normalizeCpf(cpf), pageable);
        } else if (from != null && to != null) {
            page = emergencyAttendanceRepository.findByOccurrenceAtBetween(from, to, pageable);
        } else if (status != null) {
            page = emergencyAttendanceRepository.findByStatus(status, pageable);
        } else {
            page = emergencyAttendanceRepository.findAll(pageable);
        }
        return page.map(this::toDto);
    }

    @Transactional
    public EmergencyAttendanceDTO update(UUID id, UpdateEmergencyAttendanceRequest request, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(id);
        assertEditable(attendance);

        applyCommonFields(attendance, request.occurrenceAt(), request.occurrencePlace(), request.street(),
                request.streetNumber(), request.neighborhood(), request.city(), request.nearbyReference(),
                request.patientName(), request.patientAge(), request.patientCpf(), request.patientDocument(),
                request.supportFlags(), request.teamNurse(), request.teamNursingTechnician(), request.teamDriver(),
                request.communicationAt(), request.departureAt(), request.arrivalAt(), request.departureFromSceneAt(),
                request.destinationAt(), request.returnAt(), request.samuBaseAt(), request.qtaFlags(), request.natureFlags(),
                request.antecedentFlags(), request.presumedSeverity(), request.localAssessmentFlags(),
                request.confirmedSeverity(), request.consciousnessFlags(), request.motorFunctionFlags(),
                request.skinMucosaFlags(), request.respiratoryFlags(), request.cardiovascularFlags(),
                request.chiefComplaint(), request.requesterName(), request.requesterPhone(), request.requesterRelationship(),
                request.doctorName(), request.doctorCrm(), request.regulatorName(), request.regulatorContact(),
                request.digestiveFlags(), request.urinaryFlags(), request.chiefComplaintFlags(), request.chiefComplaintDescription(),
                request.diagnosisFlags(), request.diagnosisOther(), request.interventions(), request.nursingEvolution(),
                request.hasPatientBelongings(), request.patientBelongingsDescription(),
                request.procedureRespiratoryFlags(), request.procedureVenousFlags(), request.procedureGeneralFlags(),
                request.procedureAdvancedFlags(), request.procedureVentilationFlags(), request.procedureOtherText(),
                request.destinationLabel(), request.destinationOther(), request.notes(),
                request.releasedOnScene(), request.refusedRemoval(), request.refusedCare());
        validateRefusalEvidenceOnUpdate(attendance, request.refusedRemoval(), request.refusedCare());
        attendance.setLastUpdatedBy(actor);
        attendance = emergencyAttendanceRepository.save(attendance);
        appendTherapeuticGuidelines(attendance, request.therapeuticGuidelines());

        saveAudit(attendance, actor, EmergencyAuditAction.UPDATED, "Emergency attendance updated", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO start(UUID id, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(id);
        if (attendance.getStatus() != EmergencyAttendanceStatus.OPEN) {
            throw new InvalidAttendanceStatusException(null, "Only OPEN emergency attendance can be started");
        }
        attendance.setStatus(EmergencyAttendanceStatus.IN_PROGRESS);
        attendance.setLastUpdatedBy(actor);
        attendance = emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.STARTED, "Emergency attendance started", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO close(UUID id, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(id);
        if (attendance.getStatus() != EmergencyAttendanceStatus.OPEN && attendance.getStatus() != EmergencyAttendanceStatus.IN_PROGRESS) {
            throw new InvalidAttendanceStatusException(null, "Only OPEN or IN_PROGRESS emergency attendance can be closed");
        }
        assertRefusalEvidenceIfNeeded(attendance);
        attendance.setStatus(EmergencyAttendanceStatus.CLOSED);
        attendance.setLastUpdatedBy(actor);
        attendance = emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.CLOSED, "Emergency attendance closed", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO review(UUID id, EmergencyReviewRequest request, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        if (principal.role() != UserRole.OPERATOR) {
            throw new AccessDeniedException("Operator role required for emergency review");
        }
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(id);
        if (attendance.getStatus() != EmergencyAttendanceStatus.CLOSED) {
            throw new InvalidAttendanceStatusException(null, "Only CLOSED emergency attendance can be reviewed");
        }
        attendance.setStatus(EmergencyAttendanceStatus.REVIEWED);
        attendance.setReviewedAt(Instant.now());
        attendance.setReviewedBy(actor);
        attendance.setReviewDecision(parseReviewDecision(request.decision()));
        attendance.setReviewNotes(trimToNull(request.notes()));
        attendance.setLastUpdatedBy(actor);
        attendance = emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.REVIEWED, "Emergency attendance reviewed", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO addVitalSign(UUID attendanceId, AddEmergencyVitalSignRequest request, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(attendanceId);
        assertEditable(attendance);

        EmergencyVitalSign vitalSign = new EmergencyVitalSign();
        vitalSign.setAttendance(attendance);
        vitalSign.setMeasuredAt(request.measuredAt());
        vitalSign.setMomentLabel(trimToNull(request.momentLabel()));
        vitalSign.setBloodPressure(trimToNull(request.bloodPressure()));
        vitalSign.setHeartRate(request.heartRate());
        vitalSign.setRespiratoryRate(request.respiratoryRate());
        vitalSign.setOxygenSaturation(request.oxygenSaturation());
        vitalSign.setAxillaryTemperature(request.axillaryTemperature());
        vitalSign.setGlycemia(request.glycemia());
        vitalSign.setApgar(request.apgar());
        emergencyVitalSignRepository.save(vitalSign);

        attendance.setLastUpdatedBy(actor);
        emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.UPDATED, "Vital sign added", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO addProcedure(UUID attendanceId, AddEmergencyProcedureRequest request, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(attendanceId);
        assertEditable(attendance);

        EmergencyProcedureRecord procedure = new EmergencyProcedureRecord();
        procedure.setAttendance(attendance);
        procedure.setProcedureName(request.procedureName().trim());
        procedure.setNotes(trimToNull(request.notes()));
        emergencyProcedureRecordRepository.save(procedure);

        attendance.setLastUpdatedBy(actor);
        emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.UPDATED, "Procedure added", ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional
    public EmergencyAttendanceDTO addMedia(
            UUID attendanceId,
            EmergencyMediaMoment moment,
            Instant capturedAt,
            Double latitude,
            Double longitude,
            MultipartFile file,
            JwtPrincipal principal,
            String ipAddress,
            String userAgent
    ) throws IOException {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        EmergencyAttendance attendance = loadAttendance(attendanceId);
        assertEditable(attendance);
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        String contentType = trimToNull(file.getContentType());
        if (contentType == null || (!contentType.startsWith("image/") && !contentType.startsWith("video/"))) {
            throw new IllegalArgumentException("Only image/* or video/* media is accepted");
        }

        EmergencyAttendanceMedia media = new EmergencyAttendanceMedia();
        media.setAttendance(attendance);
        media.setMomentCode(moment);
        media.setCapturedAt(capturedAt != null ? capturedAt : Instant.now());
        media.setLatitude(latitude);
        media.setLongitude(longitude);
        media.setIpAddress(trimToNull(ipAddress));
        media.setContentType(contentType);
        media.setFileName(file.getOriginalFilename());
        media.setFileSizeBytes(file.getSize());
        media.setData(file.getBytes());
        emergencyAttendanceMediaRepository.save(media);

        attendance.setLastUpdatedBy(actor);
        emergencyAttendanceRepository.save(attendance);
        saveAudit(attendance, actor, EmergencyAuditAction.MEDIA_ADDED, "Emergency media added: " + moment, ipAddress, userAgent);
        return toDto(attendance);
    }

    @Transactional(readOnly = true)
    public EmergencyMediaContent getMediaContent(UUID attendanceId, UUID mediaId) {
        assertFeatureEnabled();
        EmergencyAttendanceMedia media = emergencyAttendanceMediaRepository.findByIdAndAttendance_Id(mediaId, attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyAttendanceMedia", mediaId));
        return new EmergencyMediaContent(
                media.getData(),
                media.getContentType() != null ? media.getContentType() : "application/octet-stream"
        );
    }

    @Transactional
    public EmergencyLookupResponse lookupByCpf(String rawCpf, JwtPrincipal principal, String ipAddress, String userAgent) {
        assertFeatureEnabled();
        User actor = loadUser(principal.userId());
        String cpf = normalizeCpf(rawCpf);
        Optional<Beneficiary> found = beneficiaryRepository.findByCpf(cpf);
        saveAudit(null, actor, EmergencyAuditAction.LOOKUP_CPF, "CPF lookup performed: " + maskCpf(cpf), ipAddress, userAgent);
        if (found.isEmpty()) {
            return new EmergencyLookupResponse(false, "NONE", null, null, null, cpf, null, null, null, null);
        }

        Beneficiary b = found.get();
        return new EmergencyLookupResponse(
                true,
                "BENEFICIARY",
                b.getId(),
                resolveBeneficiaryName(b),
                b.getBirthDate(),
                b.getCpf(),
                maskCardNumber(b.getCardNumber()),
                b.getPlan().getName(),
                b.getHomePhone(),
                b.getMobilePhone()
        );
    }

    private String resolveBeneficiaryName(Beneficiary beneficiary) {
        if (beneficiary.getResponsibleName() != null && !beneficiary.getResponsibleName().isBlank()) {
            return beneficiary.getResponsibleName();
        }
        if (beneficiary.getCardNumber() != null && !beneficiary.getCardNumber().isBlank()) {
            return "Carteira " + beneficiary.getCardNumber();
        }
        return beneficiary.getCpf();
    }

    private EmergencyAttendance loadAttendance(UUID id) {
        return emergencyAttendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyAttendance", id));
    }

    private User loadUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private void assertEditable(EmergencyAttendance attendance) {
        if (attendance.getStatus() == EmergencyAttendanceStatus.CLOSED || attendance.getStatus() == EmergencyAttendanceStatus.REVIEWED) {
            throw new InvalidAttendanceStatusException(null, "Closed/reviewed emergency attendance cannot be edited");
        }
    }

    private void validateRefusalEvidenceOnUpdate(EmergencyAttendance attendance, Boolean refusedRemovalPatch, Boolean refusedCarePatch) {
        boolean requestedRefusal = Boolean.TRUE.equals(refusedRemovalPatch) || Boolean.TRUE.equals(refusedCarePatch);
        if (requestedRefusal && !hasRefusalEvidence(attendance.getId())) {
            throw new IllegalArgumentException("Recusa exige mídia de evidência (foto/vídeo) com momento REFUSAL_EVIDENCE");
        }
    }

    private void assertRefusalEvidenceIfNeeded(EmergencyAttendance attendance) {
        boolean hasRefusal = Boolean.TRUE.equals(attendance.getRefusedRemoval()) || Boolean.TRUE.equals(attendance.getRefusedCare());
        if (hasRefusal && !hasRefusalEvidence(attendance.getId())) {
            throw new IllegalArgumentException("Fechamento bloqueado: adicione evidência de recusa (REFUSAL_EVIDENCE)");
        }
    }

    private boolean hasRefusalEvidence(UUID attendanceId) {
        return emergencyAttendanceMediaRepository.existsByAttendance_IdAndMomentCode(attendanceId, EmergencyMediaMoment.REFUSAL_EVIDENCE);
    }

    private void assertFeatureEnabled() {
        if (!emergencyEnabled) {
            throw new AccessDeniedException("Emergency flow is disabled for this environment");
        }
    }

    private String generateOccurrenceNumber() {
        Instant now = Instant.now();
        String date = OCCURRENCE_DATE.format(now);
        String tail = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "EMG-" + date + "-" + tail;
    }

    private static String normalizeCpf(String rawCpf) {
        String digits = NON_DIGIT.matcher(rawCpf == null ? "" : rawCpf).replaceAll("");
        if (digits.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter 11 dígitos");
        }
        return digits;
    }

    private static String normalizeCpfNullable(String rawCpf) {
        if (rawCpf == null || rawCpf.isBlank()) {
            return null;
        }
        return normalizeCpf(rawCpf);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String joinFlags(List<String> flags) {
        if (flags == null || flags.isEmpty()) {
            return null;
        }
        List<String> cleaned = new ArrayList<>();
        for (String flag : flags) {
            String normalized = trimToNull(flag);
            if (normalized != null) {
                cleaned.add(normalized.toUpperCase());
            }
        }
        return cleaned.isEmpty() ? null : String.join(",", cleaned);
    }

    private static List<String> splitFlags(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        String[] values = csv.split(",");
        List<String> out = new ArrayList<>(values.length);
        for (String value : values) {
            String cleaned = trimToNull(value);
            if (cleaned != null) {
                out.add(cleaned);
            }
        }
        return out;
    }

    private static EmergencySeverity parseSeverity(String severity) {
        if (severity == null || severity.isBlank()) {
            return null;
        }
        try {
            return EmergencySeverity.valueOf(severity.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Severidade inválida: " + severity);
        }
    }

    private static EmergencyReviewDecision parseReviewDecision(String decision) {
        try {
            return EmergencyReviewDecision.valueOf(decision.trim().toUpperCase());
        } catch (Exception ex) {
            throw new IllegalArgumentException("Decisão de revisão inválida: " + decision);
        }
    }

    private static String maskCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return "***";
        }
        return "***" + cpf.substring(3, 9) + "**";
    }

    private static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }

    private void saveAudit(EmergencyAttendance attendance, User actor, EmergencyAuditAction action, String summary, String ipAddress, String userAgent) {
        EmergencyAuditEvent event = new EmergencyAuditEvent();
        event.setAttendance(attendance);
        event.setUser(actor);
        event.setAction(action);
        event.setSummary(summary);
        event.setIpAddress(trimToNull(ipAddress));
        event.setUserAgent(trimToNull(userAgent));
        emergencyAuditEventRepository.save(event);
    }

    private void applyCommonFields(
            EmergencyAttendance attendance,
            Instant occurrenceAt,
            String occurrencePlace,
            String street,
            String streetNumber,
            String neighborhood,
            String city,
            String nearbyReference,
            String patientName,
            Integer patientAge,
            String patientCpf,
            String patientDocument,
            List<String> supportFlags,
            String teamNurse,
            String teamNursingTechnician,
            String teamDriver,
            Instant communicationAt,
            Instant departureAt,
            Instant arrivalAt,
            Instant departureFromSceneAt,
            Instant destinationAt,
            Instant returnAt,
            Instant samuBaseAt,
            List<String> qtaFlags,
            List<String> natureFlags,
            List<String> antecedentFlags,
            String presumedSeverity,
            List<String> localAssessmentFlags,
            String confirmedSeverity,
            List<String> consciousnessFlags,
            List<String> motorFunctionFlags,
            List<String> skinMucosaFlags,
            List<String> respiratoryFlags,
            List<String> cardiovascularFlags,
            String chiefComplaint,
            String requesterName,
            String requesterPhone,
            String requesterRelationship,
            String doctorName,
            String doctorCrm,
            String regulatorName,
            String regulatorContact,
            List<String> digestiveFlags,
            List<String> urinaryFlags,
            List<String> chiefComplaintFlags,
            String chiefComplaintDescription,
            List<String> diagnosisFlags,
            String diagnosisOther,
            String interventions,
            String nursingEvolution,
            Boolean hasPatientBelongings,
            String patientBelongingsDescription,
            List<String> procedureRespiratoryFlags,
            List<String> procedureVenousFlags,
            List<String> procedureGeneralFlags,
            List<String> procedureAdvancedFlags,
            List<String> procedureVentilationFlags,
            String procedureOtherText,
            String destinationLabel,
            String destinationOther,
            String notes,
            Boolean releasedOnScene,
            Boolean refusedRemoval,
            Boolean refusedCare
    ) {
        if (occurrenceAt != null) attendance.setOccurrenceAt(occurrenceAt);
        if (occurrencePlace != null) attendance.setOccurrencePlace(trimToNull(occurrencePlace));
        if (street != null) attendance.setStreet(trimToNull(street));
        if (streetNumber != null) attendance.setStreetNumber(trimToNull(streetNumber));
        if (neighborhood != null) attendance.setNeighborhood(trimToNull(neighborhood));
        if (city != null) attendance.setCity(trimToNull(city));
        if (nearbyReference != null) attendance.setNearbyReference(trimToNull(nearbyReference));
        if (patientName != null) attendance.setPatientName(trimToNull(patientName));
        if (patientAge != null) attendance.setPatientAge(patientAge);
        if (patientCpf != null) attendance.setPatientCpf(normalizeCpfNullable(patientCpf));
        if (patientDocument != null) attendance.setPatientDocument(trimToNull(patientDocument));
        if (supportFlags != null) attendance.setSupportFlags(joinFlags(supportFlags));
        if (teamNurse != null) attendance.setTeamNurse(trimToNull(teamNurse));
        if (teamNursingTechnician != null) attendance.setTeamNursingTechnician(trimToNull(teamNursingTechnician));
        if (teamDriver != null) attendance.setTeamDriver(trimToNull(teamDriver));
        if (communicationAt != null) attendance.setCommunicationAt(communicationAt);
        if (departureAt != null) attendance.setDepartureAt(departureAt);
        if (arrivalAt != null) attendance.setArrivalAt(arrivalAt);
        if (departureFromSceneAt != null) attendance.setDepartureFromSceneAt(departureFromSceneAt);
        if (destinationAt != null) attendance.setDestinationAt(destinationAt);
        if (returnAt != null) attendance.setReturnAt(returnAt);
        if (samuBaseAt != null) attendance.setSamuBaseAt(samuBaseAt);
        if (qtaFlags != null) attendance.setQtaFlags(joinFlags(qtaFlags));
        if (natureFlags != null) attendance.setNatureFlags(joinFlags(natureFlags));
        if (antecedentFlags != null) attendance.setAntecedentFlags(joinFlags(antecedentFlags));
        if (presumedSeverity != null) attendance.setPresumedSeverity(parseSeverity(presumedSeverity));
        if (localAssessmentFlags != null) attendance.setLocalAssessmentFlags(joinFlags(localAssessmentFlags));
        if (confirmedSeverity != null) attendance.setConfirmedSeverity(parseSeverity(confirmedSeverity));
        if (consciousnessFlags != null) attendance.setConsciousnessFlags(joinFlags(consciousnessFlags));
        if (motorFunctionFlags != null) attendance.setMotorFunctionFlags(joinFlags(motorFunctionFlags));
        if (skinMucosaFlags != null) attendance.setSkinMucosaFlags(joinFlags(skinMucosaFlags));
        if (respiratoryFlags != null) attendance.setRespiratoryFlags(joinFlags(respiratoryFlags));
        if (cardiovascularFlags != null) attendance.setCardiovascularFlags(joinFlags(cardiovascularFlags));
        if (chiefComplaint != null) attendance.setChiefComplaint(trimToNull(chiefComplaint));
        if (requesterName != null) attendance.setRequesterName(trimToNull(requesterName));
        if (requesterPhone != null) attendance.setRequesterPhone(trimToNull(requesterPhone));
        if (requesterRelationship != null) attendance.setRequesterRelationship(trimToNull(requesterRelationship));
        if (doctorName != null) attendance.setDoctorName(trimToNull(doctorName));
        if (doctorCrm != null) attendance.setDoctorCrm(trimToNull(doctorCrm));
        if (regulatorName != null) attendance.setRegulatorName(trimToNull(regulatorName));
        if (regulatorContact != null) attendance.setRegulatorContact(trimToNull(regulatorContact));
        if (digestiveFlags != null) attendance.setDigestiveFlags(joinFlags(digestiveFlags));
        if (urinaryFlags != null) attendance.setUrinaryFlags(joinFlags(urinaryFlags));
        if (chiefComplaintFlags != null) attendance.setChiefComplaintFlags(joinFlags(chiefComplaintFlags));
        if (chiefComplaintDescription != null) attendance.setChiefComplaintDescription(trimToNull(chiefComplaintDescription));
        if (diagnosisFlags != null) attendance.setDiagnosisFlags(joinFlags(diagnosisFlags));
        if (diagnosisOther != null) attendance.setDiagnosisOther(trimToNull(diagnosisOther));
        if (interventions != null) attendance.setInterventions(trimToNull(interventions));
        if (nursingEvolution != null) attendance.setNursingEvolution(trimToNull(nursingEvolution));
        if (hasPatientBelongings != null) attendance.setHasPatientBelongings(hasPatientBelongings);
        if (patientBelongingsDescription != null) attendance.setPatientBelongingsDescription(trimToNull(patientBelongingsDescription));
        if (procedureRespiratoryFlags != null) attendance.setProcedureRespiratoryFlags(joinFlags(procedureRespiratoryFlags));
        if (procedureVenousFlags != null) attendance.setProcedureVenousFlags(joinFlags(procedureVenousFlags));
        if (procedureGeneralFlags != null) attendance.setProcedureGeneralFlags(joinFlags(procedureGeneralFlags));
        if (procedureAdvancedFlags != null) attendance.setProcedureAdvancedFlags(joinFlags(procedureAdvancedFlags));
        if (procedureVentilationFlags != null) attendance.setProcedureVentilationFlags(joinFlags(procedureVentilationFlags));
        if (procedureOtherText != null) attendance.setProcedureOtherText(trimToNull(procedureOtherText));
        if (destinationLabel != null) attendance.setDestinationLabel(trimToNull(destinationLabel));
        if (destinationOther != null) attendance.setDestinationOther(trimToNull(destinationOther));
        if (notes != null) attendance.setNotes(trimToNull(notes));
        if (releasedOnScene != null) attendance.setReleasedOnScene(releasedOnScene);
        if (refusedRemoval != null) attendance.setRefusedRemoval(refusedRemoval);
        if (refusedCare != null) attendance.setRefusedCare(refusedCare);
    }

    private void appendTherapeuticGuidelines(EmergencyAttendance attendance, List<TherapeuticGuidelineRequest> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        for (TherapeuticGuidelineRequest item : items) {
            if (isTherapeuticGuidelineBlank(item)) {
                continue;
            }
            EmergencyTherapeuticGuideline row = new EmergencyTherapeuticGuideline();
            row.setAttendance(attendance);
            row.setFluidType(trimToNull(item.fluidType()));
            row.setVolume(trimToNull(item.volume()));
            row.setDose(trimToNull(item.dose()));
            row.setMedication(trimToNull(item.medication()));
            row.setRoute(trimToNull(item.route()));
            row.setSchedule(trimToNull(item.schedule()));
            emergencyTherapeuticGuidelineRepository.save(row);
        }
    }

    private static boolean isTherapeuticGuidelineBlank(TherapeuticGuidelineRequest item) {
        return trimToNull(item.fluidType()) == null
                && trimToNull(item.volume()) == null
                && trimToNull(item.dose()) == null
                && trimToNull(item.medication()) == null
                && trimToNull(item.route()) == null
                && trimToNull(item.schedule()) == null;
    }

    private EmergencyAttendanceDTO toDto(EmergencyAttendance attendance) {
        List<EmergencyVitalSignDTO> vitalSigns = emergencyVitalSignRepository.findByAttendance_IdOrderByMeasuredAtAsc(attendance.getId())
                .stream()
                .map(v -> new EmergencyVitalSignDTO(
                        v.getId(),
                        v.getMeasuredAt(),
                        v.getMomentLabel(),
                        v.getBloodPressure(),
                        v.getHeartRate(),
                        v.getRespiratoryRate(),
                        v.getOxygenSaturation(),
                        v.getAxillaryTemperature(),
                        v.getGlycemia(),
                        v.getApgar(),
                        v.getCreatedAt()
                ))
                .toList();

        List<EmergencyProcedureDTO> procedures = emergencyProcedureRecordRepository.findByAttendance_IdOrderByCreatedAtAsc(attendance.getId())
                .stream()
                .map(p -> new EmergencyProcedureDTO(
                        p.getId(),
                        p.getProcedureName(),
                        p.getNotes(),
                        p.getCreatedAt()
                ))
                .toList();

        List<EmergencyAuditEventDTO> auditEvents = emergencyAuditEventRepository.findByAttendance_IdOrderByOccurredAtAsc(attendance.getId())
                .stream()
                .map(a -> new EmergencyAuditEventDTO(
                        a.getId(),
                        a.getUser().getId(),
                        a.getUser().getName(),
                        a.getAction(),
                        a.getSummary(),
                        a.getIpAddress(),
                        a.getUserAgent(),
                        a.getOccurredAt()
                ))
                .toList();

        List<EmergencyMediaDTO> media = emergencyAttendanceMediaRepository.findMediaMetadataByAttendanceId(attendance.getId());

        List<EmergencyTherapeuticGuidelineDTO> therapeuticGuidelines = emergencyTherapeuticGuidelineRepository
                .findByAttendance_IdOrderByCreatedAtAsc(attendance.getId())
                .stream()
                .map(g -> new EmergencyTherapeuticGuidelineDTO(
                        g.getId(),
                        g.getFluidType(),
                        g.getVolume(),
                        g.getDose(),
                        g.getMedication(),
                        g.getRoute(),
                        g.getSchedule(),
                        g.getCreatedAt()
                ))
                .toList();

        return new EmergencyAttendanceDTO(
                attendance.getId(),
                attendance.getOccurrenceNumber(),
                attendance.getStatus(),
                attendance.getOccurrenceAt(),
                attendance.getOccurrencePlace(),
                attendance.getStreet(),
                attendance.getStreetNumber(),
                attendance.getNeighborhood(),
                attendance.getCity(),
                attendance.getNearbyReference(),
                attendance.getPatientName(),
                attendance.getPatientAge(),
                attendance.getPatientCpf(),
                attendance.getPatientDocument(),
                splitFlags(attendance.getSupportFlags()),
                attendance.getTeamNurse(),
                attendance.getTeamNursingTechnician(),
                attendance.getTeamDriver(),
                attendance.getCommunicationAt(),
                attendance.getDepartureAt(),
                attendance.getArrivalAt(),
                attendance.getDepartureFromSceneAt(),
                attendance.getDestinationAt(),
                attendance.getReturnAt(),
                attendance.getSamuBaseAt(),
                splitFlags(attendance.getQtaFlags()),
                splitFlags(attendance.getNatureFlags()),
                splitFlags(attendance.getAntecedentFlags()),
                attendance.getPresumedSeverity(),
                splitFlags(attendance.getLocalAssessmentFlags()),
                attendance.getConfirmedSeverity(),
                splitFlags(attendance.getConsciousnessFlags()),
                splitFlags(attendance.getMotorFunctionFlags()),
                splitFlags(attendance.getSkinMucosaFlags()),
                splitFlags(attendance.getRespiratoryFlags()),
                splitFlags(attendance.getCardiovascularFlags()),
                attendance.getChiefComplaint(),
                attendance.getRequesterName(),
                attendance.getRequesterPhone(),
                attendance.getRequesterRelationship(),
                attendance.getDoctorName(),
                attendance.getDoctorCrm(),
                attendance.getRegulatorName(),
                attendance.getRegulatorContact(),
                splitFlags(attendance.getDigestiveFlags()),
                splitFlags(attendance.getUrinaryFlags()),
                splitFlags(attendance.getChiefComplaintFlags()),
                attendance.getChiefComplaintDescription(),
                therapeuticGuidelines,
                splitFlags(attendance.getDiagnosisFlags()),
                attendance.getDiagnosisOther(),
                attendance.getInterventions(),
                attendance.getNursingEvolution(),
                attendance.getHasPatientBelongings(),
                attendance.getPatientBelongingsDescription(),
                splitFlags(attendance.getProcedureRespiratoryFlags()),
                splitFlags(attendance.getProcedureVenousFlags()),
                splitFlags(attendance.getProcedureGeneralFlags()),
                splitFlags(attendance.getProcedureAdvancedFlags()),
                splitFlags(attendance.getProcedureVentilationFlags()),
                attendance.getProcedureOtherText(),
                attendance.getDestinationLabel(),
                attendance.getDestinationOther(),
                attendance.getNotes(),
                attendance.getReleasedOnScene(),
                attendance.getRefusedRemoval(),
                attendance.getRefusedCare(),
                attendance.getReviewedAt(),
                attendance.getReviewedBy() != null ? attendance.getReviewedBy().getId() : null,
                attendance.getReviewedBy() != null ? attendance.getReviewedBy().getName() : null,
                attendance.getReviewDecision(),
                attendance.getReviewNotes(),
                attendance.getCreatedBy().getId(),
                attendance.getCreatedBy().getName(),
                attendance.getLastUpdatedBy().getId(),
                attendance.getLastUpdatedBy().getName(),
                vitalSigns,
                procedures,
                media,
                auditEvents,
                attendance.getCreatedAt(),
                attendance.getUpdatedAt()
        );
    }
}
