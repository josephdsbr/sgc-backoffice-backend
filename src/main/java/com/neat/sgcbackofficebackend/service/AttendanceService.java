package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceCompanyDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceProfessionalDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceGeoEventDTO;
import com.neat.sgcbackofficebackend.dto.AttendancePhotoContent;
import com.neat.sgcbackofficebackend.dto.AttendancePhotoDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceValidationEventDTO;
import com.neat.sgcbackofficebackend.dto.ConfirmFinalRequest;
import com.neat.sgcbackofficebackend.dto.CreateAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.FinishAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.GeoPayload;
import com.neat.sgcbackofficebackend.dto.GlossAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.GlossReasonDTO;
import com.neat.sgcbackofficebackend.dto.StartAttendanceRequest;
import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.AttendanceGlossReason;
import com.neat.sgcbackofficebackend.entity.AttendanceGeoEvent;
import com.neat.sgcbackofficebackend.entity.AttendancePhoto;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.AttendanceType;
import com.neat.sgcbackofficebackend.entity.AttendanceValidationEvent;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.CompanyType;
import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorSetting;
import com.neat.sgcbackofficebackend.entity.GeoEventType;
import com.neat.sgcbackofficebackend.entity.GlossReason;
import com.neat.sgcbackofficebackend.entity.GlossScope;
import com.neat.sgcbackofficebackend.entity.GlossStage;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.entity.OperatorFinalDecision;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.PhotoMoment;
import com.neat.sgcbackofficebackend.entity.PhotoSubject;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.entity.ValidationPhase;
import com.neat.sgcbackofficebackend.repository.AttendanceGeoEventRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceGlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.AttendancePhotoRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceSpecifications;
import com.neat.sgcbackofficebackend.repository.AttendanceValidationEventRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import com.neat.sgcbackofficebackend.repository.ConfigIndicatorSettingRepository;
import com.neat.sgcbackofficebackend.repository.GlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import com.neat.sgcbackofficebackend.repository.ProfessionalRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final ProfessionalRepository professionalRepository;
    private final CompanyRepository companyRepository;
    private final InjunctionRepository injunctionRepository;
    private final UserRepository userRepository;
    private final AttendanceGeoEventRepository attendanceGeoEventRepository;
    private final AttendanceGlossReasonRepository attendanceGlossReasonRepository;
    private final GlossReasonRepository glossReasonRepository;
    private final AttendancePhotoRepository attendancePhotoRepository;
    private final GeoEnrichmentService geoEnrichmentService;
    private final ConfigIndicatorSettingRepository configIndicatorSettingRepository;
    private final AttendanceValidationEventRepository attendanceValidationEventRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            BeneficiaryRepository beneficiaryRepository,
            ProfessionalRepository professionalRepository,
            CompanyRepository companyRepository,
            InjunctionRepository injunctionRepository,
            UserRepository userRepository,
            AttendanceGeoEventRepository attendanceGeoEventRepository,
            AttendanceGlossReasonRepository attendanceGlossReasonRepository,
            GlossReasonRepository glossReasonRepository,
            AttendancePhotoRepository attendancePhotoRepository,
            GeoEnrichmentService geoEnrichmentService,
            ConfigIndicatorSettingRepository configIndicatorSettingRepository,
            AttendanceValidationEventRepository attendanceValidationEventRepository
    ) {
        this.attendanceRepository = attendanceRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.professionalRepository = professionalRepository;
        this.companyRepository = companyRepository;
        this.injunctionRepository = injunctionRepository;
        this.userRepository = userRepository;
        this.attendanceGeoEventRepository = attendanceGeoEventRepository;
        this.attendanceGlossReasonRepository = attendanceGlossReasonRepository;
        this.glossReasonRepository = glossReasonRepository;
        this.attendancePhotoRepository = attendancePhotoRepository;
        this.geoEnrichmentService = geoEnrichmentService;
        this.configIndicatorSettingRepository = configIndicatorSettingRepository;
        this.attendanceValidationEventRepository = attendanceValidationEventRepository;
    }

    @Transactional
    public AttendanceDTO create(CreateAttendanceRequest request, JwtPrincipal principal, String clientIp) {
        SecurityUtils.requireProvider();
        if (!principal.companyId().equals(request.companyId())) {
            throw new AccessDeniedException("companyId does not match token");
        }

        AttendanceType attendanceType = request.attendanceType();
        if (attendanceType == AttendanceType.INJUNCTION && request.injunctionId() == null) {
            throw new AttendanceValidationException("injunctionId is required when attendanceType is INJUNCTION");
        }

        Beneficiary beneficiary = beneficiaryRepository.findById(request.beneficiaryId())
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", request.beneficiaryId()));
        Professional professional = professionalRepository.findById(request.professionalId())
                .orElseThrow(() -> new ResourceNotFoundException("Professional", request.professionalId()));
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", request.companyId()));

        if (!professional.getCompany().getId().equals(company.getId())) {
            throw new IllegalArgumentException("Professional does not belong to the given company");
        }

        Injunction injunction = null;
        if (request.injunctionId() != null) {
            injunction = injunctionRepository.findById(request.injunctionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Injunction", request.injunctionId()));
            if (!injunction.getBeneficiary().getId().equals(beneficiary.getId())) {
                throw new IllegalArgumentException("Injunction does not belong to the beneficiary");
            }
        }

        User requester = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));

        Attendance a = new Attendance();
        a.setStatus(AttendanceStatus.REQUESTED);
        a.setAttendanceType(attendanceType);
        a.setBeneficiary(beneficiary);
        a.setProfessional(professional);
        a.setCompany(company);
        a.setInjunction(injunction);
        a.setLocationDescription(request.locationDescription());
        a.setObservation(request.observation());
        a.setHasCompanion(request.hasCompanion());
        a.setRequestedBy(requester);
        a.setRequestedAt(Instant.now());

        a = attendanceRepository.save(a);

        applyConcurrentAttendanceRules(a, ValidationPhase.CREATE);

        persistGeoEvent(a, GeoEventType.REQUEST, request.geo(), clientIp);

        return getById(a.getId(), principal);
    }

    @Transactional(readOnly = true)
    public AttendanceDTO getById(UUID id, JwtPrincipal principal) {
        Attendance a = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", id));
        assertCanAccess(a, principal);
        return toFullDto(a);
    }

    /**
     * Retorna bytes da foto e o content-type persistido. Garante que a foto pertence ao atendimento.
     */
    @Transactional(readOnly = true)
    public AttendancePhotoContent getPhotoContent(UUID attendanceId, UUID photoId, JwtPrincipal principal) {
        Attendance a = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", attendanceId));
        assertCanAccess(a, principal);
        AttendancePhoto photo = attendancePhotoRepository.findByIdAndAttendance_Id(photoId, attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("AttendancePhoto", photoId));
        return new AttendancePhotoContent(
                photo.getData(),
                photo.getContentType() != null ? photo.getContentType() : "application/octet-stream"
        );
    }

    @Transactional(readOnly = true)
    public Page<AttendanceDTO> list(
            Pageable pageable,
            AttendanceStatus status,
            AttendanceType attendanceType,
            JwtPrincipal principal,
            UUID companyIdHeader,
            UUID attendanceId,
            UUID beneficiaryId,
            UUID procedureId,
            Instant requestedFrom,
            Instant requestedTo
    ) {
        if (requestedFrom != null && requestedTo != null && requestedFrom.isAfter(requestedTo)) {
            throw new IllegalArgumentException("requestedFrom must be before or equal to requestedTo");
        }
        UUID companyScope = isGlobalOperatorScope(principal) ? null : requireCompanyScope(principal, companyIdHeader);
        Specification<Attendance> spec = AttendanceSpecifications.withFilters(
                companyScope,
                status,
                attendanceType,
                attendanceId,
                beneficiaryId,
                procedureId,
                requestedFrom,
                requestedTo
        );
        return attendanceRepository.findAll(spec, pageable).map(this::toFullDto);
    }

    /**
     * Operadora vê pedidos de todas as prestadoras: papel OPERATOR ou empresa com {@link CompanyType#OPERATOR}.
     */
    private boolean isGlobalOperatorScope(JwtPrincipal principal) {
        if (principal.role() == UserRole.OPERATOR) {
            return true;
        }
        Company company = companyRepository.findById(principal.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", principal.companyId()));
        return company.getCompanyType() == CompanyType.OPERATOR;
    }

    private UUID requireCompanyScope(JwtPrincipal principal, UUID companyIdHeader) {
        if (principal.companyId() != null) {
            return principal.companyId();
        }
        if (companyIdHeader != null) {
            return companyIdHeader;
        }
        throw new AccessDeniedException("companyId claim is required or X-Company-Id header must be provided");
    }

    @Transactional
    public AttendanceDTO approveStart(UUID id, JwtPrincipal principal) {
        Attendance a = loadAttendance(id);
        if (a.getStatus() != AttendanceStatus.REQUESTED) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Only REQUESTED attendances can be approved");
        }
        User operator = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));
        a.setStatus(AttendanceStatus.START_APPROVED);
        a.setStartApprovedAt(Instant.now());
        a.setStartApprovedBy(operator);
        attendanceRepository.save(a);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO glossStart(UUID id, GlossAttendanceRequest request, JwtPrincipal principal) {
        SecurityUtils.requireOperator();
        Attendance a = loadAttendance(id);
        if (a.getStatus() != AttendanceStatus.REQUESTED) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Only REQUESTED attendances can be glossed at start");
        }
        User operator = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));

        List<GlossReason> reasons = validateGlossReasons(request.reasonIds(), GlossStage.START);
        for (GlossReason gr : reasons) {
            AttendanceGlossReason link = new AttendanceGlossReason();
            link.setAttendance(a);
            link.setGlossReason(gr);
            link.setStage(GlossStage.START);
            link.setNotes(request.notes());
            attendanceGlossReasonRepository.save(link);
        }

        a.setStatus(AttendanceStatus.START_GLOSSED);
        a.setStartGlossedAt(Instant.now());
        a.setStartGlossedBy(operator);
        attendanceRepository.save(a);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO start(UUID id, StartAttendanceRequest request, JwtPrincipal principal, String clientIp) {
        SecurityUtils.requireProvider();
        Attendance a = loadAttendance(id);
        SecurityUtils.requireSameCompany(a.getCompany().getId());

        if (a.getStatus() != AttendanceStatus.START_APPROVED) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Attendance must be START_APPROVED to start");
        }

        applyConcurrentAttendanceRules(a, ValidationPhase.START);
        assertStartPrerequisites(a, request);

        if (request.locationDescription() != null) {
            a.setLocationDescription(request.locationDescription());
        }
        if (request.observation() != null) {
            a.setObservation(request.observation());
        }
        a.setStatus(AttendanceStatus.IN_PROGRESS);
        a.setStartedAt(Instant.now());
        attendanceRepository.save(a);

        persistGeoEvent(a, GeoEventType.START, request.geo(), clientIp);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO finish(UUID id, FinishAttendanceRequest request, JwtPrincipal principal, String clientIp) {
        SecurityUtils.requireProvider();
        Attendance a = loadAttendance(id);
        SecurityUtils.requireSameCompany(a.getCompany().getId());

        if (a.getStatus() != AttendanceStatus.IN_PROGRESS) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Only IN_PROGRESS attendances can be finished");
        }

        if (request != null && request.observation() != null) {
            a.setObservation(request.observation());
        }

        Instant finishedAt = Instant.now();
        a.setFinishedAt(finishedAt);

        if (a.getStartedAt() != null && a.getInjunction() != null) {
            Procedure proc = a.getInjunction().getProcedure();
            Integer expectedMinutes = proc.getExpectedApplicationMinutes();
            if (expectedMinutes != null && expectedMinutes > 0) {
                long actualMinutes = Duration.between(a.getStartedAt(), finishedAt).toMinutes();
                if (actualMinutes > expectedMinutes) {
                    Optional<ConfigIndicatorSetting> overlapOpt = configIndicatorSettingRepository
                            .findByIndicator(ConfigIndicator.TIME_OVERLAP)
                            .filter(s -> Boolean.TRUE.equals(s.getActive()));
                    if (overlapOpt.isPresent()) {
                        ConfigIndicatorAction action = overlapOpt.get().getValueCode();
                        if (action == ConfigIndicatorAction.INFORM || action == ConfigIndicatorAction.BLOCK) {
                            String details = String.format(
                                    "expectedApplicationMinutes=%d, actualMinutes=%d, procedureId=%s",
                                    expectedMinutes, actualMinutes, proc.getId());
                            persistValidationEvent(
                                    a,
                                    ValidationPhase.FINISH,
                                    ConfigIndicator.TIME_OVERLAP,
                                    action,
                                    null,
                                    details
                            );
                        }
                    }
                }
            }
        }

        a.setStatus(AttendanceStatus.FINISHED_PENDING_REVIEW);
        attendanceRepository.save(a);

        persistGeoEvent(a, GeoEventType.FINISH, request != null ? request.geo() : null, clientIp);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO confirmFinal(UUID id, ConfirmFinalRequest request, JwtPrincipal principal) {
        Attendance a = loadAttendance(id);
        if (a.getStatus() != AttendanceStatus.FINISHED_PENDING_REVIEW) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Only FINISHED_PENDING_REVIEW can be confirmed");
        }
        User operator = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));
        a.setStatus(AttendanceStatus.FINISHED_CONFIRMED);
        a.setOperatorFinalDecision(OperatorFinalDecision.CONFIRMED);
        a.setOperatorFinalDecisionAt(Instant.now());
        a.setOperatorFinalDecisionBy(operator);
        a.setOperatorFinalNotes(request != null ? request.notes() : null);
        attendanceRepository.save(a);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO glossFinal(UUID id, GlossAttendanceRequest request, JwtPrincipal principal) {
        Attendance a = loadAttendance(id);
        if (a.getStatus() != AttendanceStatus.FINISHED_PENDING_REVIEW) {
            throw new InvalidAttendanceStatusException(a.getStatus(), "Only FINISHED_PENDING_REVIEW can receive final gloss");
        }
        User operator = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));

        List<GlossReason> reasons = validateGlossReasons(request.reasonIds(), GlossStage.FINAL);
        for (GlossReason gr : reasons) {
            AttendanceGlossReason link = new AttendanceGlossReason();
            link.setAttendance(a);
            link.setGlossReason(gr);
            link.setStage(GlossStage.FINAL);
            link.setNotes(request.notes());
            attendanceGlossReasonRepository.save(link);
        }

        a.setStatus(AttendanceStatus.FINISHED_GLOSSED);
        a.setOperatorFinalDecision(OperatorFinalDecision.GLOSSED);
        a.setOperatorFinalDecisionAt(Instant.now());
        a.setOperatorFinalDecisionBy(operator);
        a.setOperatorFinalNotes(request.notes());
        attendanceRepository.save(a);
        return getById(id, principal);
    }

    @Transactional
    public AttendancePhotoDTO addPhoto(
            UUID attendanceId,
            PhotoSubject subject,
            PhotoMoment moment,
            Double latitude,
            Double longitude,
            MultipartFile file,
            JwtPrincipal principal,
            String clientIp
    ) throws IOException {
        SecurityUtils.requireProvider();
        Attendance a = loadAttendance(attendanceId);
        SecurityUtils.requireSameCompany(a.getCompany().getId());

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        AttendancePhoto photo = new AttendancePhoto();
        photo.setAttendance(a);
        photo.setSubject(subject);
        photo.setMoment(moment);
        photo.setCapturedAt(Instant.now());
        photo.setLatitude(latitude);
        photo.setLongitude(longitude);
        photo.setIpAddress(clientIp);
        photo.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        photo.setFileName(file.getOriginalFilename());
        photo.setFileSizeBytes(file.getSize());
        photo.setData(file.getBytes());
        photo = attendancePhotoRepository.save(photo);

        return new AttendancePhotoDTO(
                photo.getId(),
                photo.getSubject(),
                photo.getMoment(),
                photo.getCapturedAt(),
                photo.getLatitude(),
                photo.getLongitude(),
                photo.getIpAddress(),
                photo.getContentType(),
                photo.getFileName(),
                photo.getFileSizeBytes()
        );
    }

    private Attendance loadAttendance(UUID id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", id));
    }

    private void assertCanAccess(Attendance a, JwtPrincipal principal) {
        if (isGlobalOperatorScope(principal)) {
            return;
        }
        if (!a.getCompany().getId().equals(principal.companyId())) {
            throw new AccessDeniedException("Not allowed to access this attendance");
        }
    }

    private List<GlossReason> validateGlossReasons(List<UUID> reasonIds, GlossStage stage) {
        List<GlossReason> list = new ArrayList<>();
        for (UUID rid : reasonIds) {
            GlossReason gr = glossReasonRepository.findById(rid)
                    .orElseThrow(() -> new ResourceNotFoundException("GlossReason", rid));
            if (!Boolean.TRUE.equals(gr.getActive())) {
                throw new IllegalArgumentException("Gloss reason inactive: " + rid);
            }
            boolean ok = switch (stage) {
                case START -> gr.getScope() == GlossScope.START || gr.getScope() == GlossScope.BOTH;
                case FINAL -> gr.getScope() == GlossScope.FINAL || gr.getScope() == GlossScope.BOTH;
            };
            if (!ok) {
                throw new IllegalArgumentException("Gloss reason scope does not match stage: " + gr.getCode());
            }
            list.add(gr);
        }
        return list;
    }

    /**
     * Antes de iniciar: fotos de biometria (momento START) e metadados de localização quando os indicadores
     * estiverem ativos com {@code value_code = S} (SIM).
     */
    private void assertStartPrerequisites(Attendance a, StartAttendanceRequest request) {
        if (isIndicatorYesRequired(ConfigIndicator.BENEFICIARY_BIOMETRY)) {
            if (!attendancePhotoRepository.existsByAttendance_IdAndSubjectAndMoment(
                    a.getId(), PhotoSubject.BENEFICIARY, PhotoMoment.START)) {
                throw new AttendancePrerequisiteException(
                        "É obrigatória a foto de biometria do beneficiário (início do atendimento).");
            }
        }
        if (a.isHasCompanion() && isIndicatorYesRequired(ConfigIndicator.COMPANION_BIOMETRY)) {
            if (!attendancePhotoRepository.existsByAttendance_IdAndSubjectAndMoment(
                    a.getId(), PhotoSubject.COMPANION, PhotoMoment.START)) {
                throw new AttendancePrerequisiteException(
                        "É obrigatória a foto de biometria do acompanhante (início do atendimento).");
            }
        }
        if (isIndicatorYesRequired(ConfigIndicator.PROFESSIONAL_BIOMETRY)) {
            if (!attendancePhotoRepository.existsByAttendance_IdAndSubjectAndMoment(
                    a.getId(), PhotoSubject.PROFESSIONAL, PhotoMoment.START)) {
                throw new AttendancePrerequisiteException(
                        "É obrigatória a foto de biometria do profissional (início do atendimento).");
            }
        }
        if (isIndicatorYesRequired(ConfigIndicator.METADATA_INTEGRATION)) {
            if (!hasLocationMetadata(a.getId(), request)) {
                throw new AttendancePrerequisiteException(
                        "São obrigatórios metadados de localização: envie geo (latitude/longitude) no início, "
                                + "ou possua evento de geo com coordenadas do dispositivo, "
                                + "ou foto de início com latitude e longitude.");
            }
        }
    }

    private boolean isIndicatorYesRequired(ConfigIndicator indicator) {
        return configIndicatorSettingRepository.findByIndicator(indicator)
                .filter(s -> Boolean.TRUE.equals(s.getActive()))
                .map(ConfigIndicatorSetting::getValueCode)
                .filter(code -> code == ConfigIndicatorAction.YES)
                .isPresent();
    }

    private boolean hasLocationMetadata(UUID attendanceId, StartAttendanceRequest request) {
        if (request != null && request.geo() != null
                && request.geo().deviceLatitude() != null
                && request.geo().deviceLongitude() != null) {
            return true;
        }
        if (attendanceGeoEventRepository
                .existsByAttendance_IdAndDeviceLatitudeIsNotNullAndDeviceLongitudeIsNotNull(attendanceId)) {
            return true;
        }
        return attendancePhotoRepository
                .existsByAttendance_IdAndMomentAndLatitudeIsNotNullAndLongitudeIsNotNull(attendanceId, PhotoMoment.START);
    }

    private void applyConcurrentAttendanceRules(Attendance attendance, ValidationPhase phase) {
        UUID profId = attendance.getProfessional().getId();
        UUID benId = attendance.getBeneficiary().getId();

        if (attendanceRepository.existsByProfessionalIdAndStatus(profId, AttendanceStatus.IN_PROGRESS)) {
            Optional<Attendance> other = attendanceRepository
                    .findFirstByProfessional_IdAndStatusOrderByStartedAtDesc(profId, AttendanceStatus.IN_PROGRESS);
            ConfigIndicatorAction action = resolveInformBlockAction(ConfigIndicator.PROFESSIONAL_IN_PROGRESS_CONFLICT);
            String details = other.map(o -> "relatedAttendanceId=" + o.getId()).orElse(null);
            AttendanceValidationEvent saved = persistValidationEvent(
                    attendance,
                    phase,
                    ConfigIndicator.PROFESSIONAL_IN_PROGRESS_CONFLICT,
                    action,
                    other.orElse(null),
                    details
            );
            if (action == ConfigIndicatorAction.BLOCK) {
                throw new ProfessionalAlreadyInProgressException(
                        "Professional already has an attendance in progress",
                        saved.getId()
                );
            }
        }

        if (attendanceRepository.existsByBeneficiary_IdAndStatus(benId, AttendanceStatus.IN_PROGRESS)) {
            Optional<Attendance> other = attendanceRepository
                    .findFirstByBeneficiary_IdAndStatusOrderByStartedAtDesc(benId, AttendanceStatus.IN_PROGRESS);
            ConfigIndicatorAction action = resolveInformBlockAction(ConfigIndicator.BENEFICIARY_IN_PROGRESS_CONFLICT);
            String details = other.map(o -> "relatedAttendanceId=" + o.getId()).orElse(null);
            AttendanceValidationEvent saved = persistValidationEvent(
                    attendance,
                    phase,
                    ConfigIndicator.BENEFICIARY_IN_PROGRESS_CONFLICT,
                    action,
                    other.orElse(null),
                    details
            );
            if (action == ConfigIndicatorAction.BLOCK) {
                throw new BeneficiaryAlreadyInProgressException(
                        "Beneficiary already has an attendance in progress",
                        saved.getId()
                );
            }
        }
    }

    private ConfigIndicatorAction resolveInformBlockAction(ConfigIndicator indicator) {
        return configIndicatorSettingRepository.findByIndicator(indicator)
                .filter(s -> Boolean.TRUE.equals(s.getActive()))
                .map(ConfigIndicatorSetting::getValueCode)
                .filter(code -> code == ConfigIndicatorAction.INFORM || code == ConfigIndicatorAction.BLOCK)
                .orElse(ConfigIndicatorAction.BLOCK);
    }

    private AttendanceValidationEvent persistValidationEvent(
            Attendance attendance,
            ValidationPhase phase,
            ConfigIndicator indicator,
            ConfigIndicatorAction outcome,
            Attendance relatedAttendance,
            String details
    ) {
        AttendanceValidationEvent e = new AttendanceValidationEvent();
        e.setAttendance(attendance);
        e.setPhase(phase);
        e.setIndicator(indicator);
        e.setOutcome(outcome);
        e.setRelatedAttendance(relatedAttendance);
        e.setDetails(details);
        return attendanceValidationEventRepository.save(e);
    }

    private void persistGeoEvent(Attendance attendance, GeoEventType type, GeoPayload geo, String clientIp) {
        AttendanceGeoEvent ev = new AttendanceGeoEvent();
        ev.setAttendance(attendance);
        ev.setEventType(type);
        ev.setCapturedAt(Instant.now());
        if (geo != null) {
            ev.setDeviceLatitude(geo.deviceLatitude());
            ev.setDeviceLongitude(geo.deviceLongitude());
        }
        geoEnrichmentService.enrichFromIp(ev, clientIp);
        attendanceGeoEventRepository.save(ev);
    }

    private AttendanceDTO toFullDto(Attendance a) {
        List<AttendanceGeoEvent> geoList = attendanceGeoEventRepository.findByAttendance_IdOrderByCapturedAtAsc(a.getId());
        List<AttendanceGeoEventDTO> geoDtos = geoList.stream().map(this::toGeoDto).toList();

        List<AttendanceGlossReason> glossLinks = attendanceGlossReasonRepository.findByAttendance_Id(a.getId());
        List<GlossReasonDTO> startGloss = glossLinks.stream()
                .filter(l -> l.getStage() == GlossStage.START)
                .map(l -> toGlossReasonDto(l.getGlossReason()))
                .toList();
        List<GlossReasonDTO> finalGloss = glossLinks.stream()
                .filter(l -> l.getStage() == GlossStage.FINAL)
                .map(l -> toGlossReasonDto(l.getGlossReason()))
                .toList();

        List<AttendanceValidationEvent> validationList =
                attendanceValidationEventRepository.findByAttendance_IdOrderByOccurredAtAsc(a.getId());
        List<AttendanceValidationEventDTO> validationDtos = validationList.stream().map(this::toValidationEventDto).toList();

        List<AttendancePhotoDTO> photoDtos = attendancePhotoRepository.findPhotoMetadataByAttendanceId(a.getId());

        return new AttendanceDTO(
                a.getId(),
                a.getStatus(),
                a.getAttendanceType(),
                a.getBeneficiary().getId(),
                resolveBeneficiaryName(a.getBeneficiary()),
                a.getBeneficiary().getCardNumber(),
                a.getBeneficiary().getCpf(),
                a.getProfessional().getId(),
                a.getCompany().getId(),
                toAttendanceProfessionalDto(a.getProfessional()),
                toAttendanceCompanyDto(a.getCompany()),
                a.getInjunction() != null ? a.getInjunction().getId() : null,
                a.getInjunction() != null ? a.getInjunction().getInjunctionText() : null,
                a.getLocationDescription(),
                a.getObservation(),
                a.isHasCompanion(),
                a.getRequestedAt(),
                a.getRequestedBy() != null ? a.getRequestedBy().getId() : null,
                a.getStartApprovedAt(),
                a.getStartGlossedAt(),
                a.getStartedAt(),
                a.getFinishedAt(),
                a.getOperatorFinalDecisionAt(),
                a.getOperatorFinalDecision(),
                a.getOperatorFinalNotes(),
                geoDtos,
                startGloss,
                finalGloss,
                validationDtos,
                photoDtos,
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }

    private static AttendanceProfessionalDTO toAttendanceProfessionalDto(Professional p) {
        return new AttendanceProfessionalDTO(
                p.getId(),
                p.getName(),
                p.getCpf(),
                p.getPhone(),
                p.getCrm(),
                p.getEmail()
        );
    }

    private static AttendanceCompanyDTO toAttendanceCompanyDto(Company c) {
        Boolean active = c.getActive();
        return new AttendanceCompanyDTO(
                c.getId(),
                c.getCompanyType() != null ? c.getCompanyType().name() : null,
                c.getCnpj(),
                c.getLegalName(),
                c.getTradeName(),
                c.getEmail(),
                c.getPrimaryPhone(),
                c.getSecondaryPhone(),
                active != null && active,
                toAddressDto(c.getAddress())
        );
    }

    private static AddressDTO toAddressDto(Address a) {
        if (a == null) {
            return null;
        }
        return new AddressDTO(
                a.getId(),
                a.getPostalCode(),
                a.getStreet(),
                a.getNumber(),
                a.getNeighborhood(),
                a.getCity(),
                a.getCountry()
        );
    }

    private AttendanceValidationEventDTO toValidationEventDto(AttendanceValidationEvent e) {
        return new AttendanceValidationEventDTO(
                e.getId(),
                e.getPhase(),
                e.getIndicator(),
                e.getOutcome(),
                e.getRelatedAttendance() != null ? e.getRelatedAttendance().getId() : null,
                e.getDetails(),
                e.getOccurredAt()
        );
    }

    private String resolveBeneficiaryName(Beneficiary beneficiary) {
        if (beneficiary.getResponsibleName() != null && !beneficiary.getResponsibleName().isBlank()) {
            return beneficiary.getResponsibleName();
        }
        // Modelo atual não tem "name" no beneficiary; usa fallback estável para identificação na listagem.
        if (beneficiary.getCardNumber() != null && !beneficiary.getCardNumber().isBlank()) {
            return "Carteira " + beneficiary.getCardNumber();
        }
        return beneficiary.getCpf();
    }

    private AttendanceGeoEventDTO toGeoDto(AttendanceGeoEvent e) {
        return new AttendanceGeoEventDTO(
                e.getId(),
                e.getEventType(),
                e.getCapturedAt(),
                e.getDeviceLatitude(),
                e.getDeviceLongitude(),
                e.getIpAddress(),
                e.getIpCountry(),
                e.getIpRegion(),
                e.getIpCity(),
                e.getIpLatitude(),
                e.getIpLongitude(),
                e.getIsp(),
                e.getIpOrganization(),
                e.getVpn(),
                e.getConnectionType()
        );
    }

    private GlossReasonDTO toGlossReasonDto(GlossReason g) {
        return new GlossReasonDTO(
                g.getId(),
                g.getCode(),
                g.getName(),
                g.getDescription(),
                g.getScope(),
                g.getActive()
        );
    }
}
