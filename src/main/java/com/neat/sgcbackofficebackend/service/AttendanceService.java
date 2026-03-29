package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AttendanceDTO;
import com.neat.sgcbackofficebackend.dto.AttendanceGeoEventDTO;
import com.neat.sgcbackofficebackend.dto.AttendancePhotoDTO;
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
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.GeoEventType;
import com.neat.sgcbackofficebackend.entity.GlossReason;
import com.neat.sgcbackofficebackend.entity.GlossScope;
import com.neat.sgcbackofficebackend.entity.GlossStage;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.entity.OperatorFinalDecision;
import com.neat.sgcbackofficebackend.entity.PhotoMoment;
import com.neat.sgcbackofficebackend.entity.PhotoSubject;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.AttendanceGeoEventRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceGlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.AttendancePhotoRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import com.neat.sgcbackofficebackend.repository.GlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import com.neat.sgcbackofficebackend.repository.ProfessionalRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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
            GeoEnrichmentService geoEnrichmentService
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
    }

    @Transactional
    public AttendanceDTO create(CreateAttendanceRequest request, JwtPrincipal principal, String clientIp) {
        SecurityUtils.requireProvider();
        if (!principal.companyId().equals(request.companyId())) {
            throw new org.springframework.security.access.AccessDeniedException("companyId does not match token");
        }

        if (attendanceRepository.existsByProfessionalIdAndStatus(request.professionalId(), AttendanceStatus.IN_PROGRESS)) {
            throw new ProfessionalAlreadyInProgressException("Professional already has an attendance in progress");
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
        a.setBeneficiary(beneficiary);
        a.setProfessional(professional);
        a.setCompany(company);
        a.setInjunction(injunction);
        a.setLocationDescription(request.locationDescription());
        a.setObservation(request.observation());
        a.setRequestedBy(requester);
        a.setRequestedAt(Instant.now());

        a = attendanceRepository.save(a);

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

    @Transactional(readOnly = true)
    public Page<AttendanceDTO> list(Pageable pageable, AttendanceStatus status, JwtPrincipal principal) {
        Page<Attendance> page;
        if (principal.role() == UserRole.OPERATOR) {
            if (status != null) {
                page = attendanceRepository.findByStatus(status, pageable);
            } else {
                page = attendanceRepository.findAll(pageable);
            }
        } else {
            if (status != null) {
                page = attendanceRepository.findByCompany_IdAndStatus(principal.companyId(), status, pageable);
            } else {
                page = attendanceRepository.findByCompany_Id(principal.companyId(), pageable);
            }
        }
        return page.map(a -> toFullDto(a));
    }

    @Transactional
    public AttendanceDTO approveStart(UUID id, JwtPrincipal principal) {
        SecurityUtils.requireOperator();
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

        if (attendanceRepository.existsByProfessionalIdAndStatus(a.getProfessional().getId(), AttendanceStatus.IN_PROGRESS)) {
            throw new ProfessionalAlreadyInProgressException("Professional already has an attendance in progress");
        }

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

        if (request.observation() != null) {
            a.setObservation(request.observation());
        }
        a.setStatus(AttendanceStatus.FINISHED_PENDING_REVIEW);
        a.setFinishedAt(Instant.now());
        attendanceRepository.save(a);

        persistGeoEvent(a, GeoEventType.FINISH, request.geo(), clientIp);
        return getById(id, principal);
    }

    @Transactional
    public AttendanceDTO confirmFinal(UUID id, ConfirmFinalRequest request, JwtPrincipal principal) {
        SecurityUtils.requireOperator();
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
        SecurityUtils.requireOperator();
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
            JwtPrincipal principal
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
        if (principal.role() == UserRole.OPERATOR) {
            return;
        }
        if (!a.getCompany().getId().equals(principal.companyId())) {
            throw new org.springframework.security.access.AccessDeniedException("Not allowed to access this attendance");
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

        return new AttendanceDTO(
                a.getId(),
                a.getStatus(),
                a.getBeneficiary().getId(),
                a.getProfessional().getId(),
                a.getCompany().getId(),
                a.getInjunction() != null ? a.getInjunction().getId() : null,
                a.getLocationDescription(),
                a.getObservation(),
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
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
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
