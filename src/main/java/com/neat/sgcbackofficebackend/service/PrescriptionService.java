package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreatePrescriptionRequest;
import com.neat.sgcbackofficebackend.dto.PrescriptionDTO;
import com.neat.sgcbackofficebackend.dto.PrescriptionItemDTO;
import com.neat.sgcbackofficebackend.dto.PrescriptionItemRequest;
import com.neat.sgcbackofficebackend.dto.UpdatePrescriptionRequest;
import com.neat.sgcbackofficebackend.dto.UpdatePrescriptionStatusRequest;
import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.Prescription;
import com.neat.sgcbackofficebackend.entity.PrescriptionItem;
import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.repository.AttendanceRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.PrescriptionRepository;
import com.neat.sgcbackofficebackend.repository.PrescriptionSpecifications;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final CompanyService companyService;
    private final BeneficiaryRepository beneficiaryRepository;
    private final ProfessionalRepository professionalRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            CompanyService companyService,
            BeneficiaryRepository beneficiaryRepository,
            ProfessionalRepository professionalRepository,
            AttendanceRepository attendanceRepository,
            UserRepository userRepository
    ) {
        this.prescriptionRepository = prescriptionRepository;
        this.companyService = companyService;
        this.beneficiaryRepository = beneficiaryRepository;
        this.professionalRepository = professionalRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<PrescriptionDTO> findAll(
            Pageable pageable,
            UUID companyId,
            UUID beneficiaryId,
            UUID attendanceId,
            PrescriptionStatus status,
            Instant issuedFrom,
            Instant issuedTo,
            JwtPrincipal principal
    ) {
        UUID scopedCompanyId = resolveListCompanyScope(principal, companyId);
        Specification<Prescription> spec = PrescriptionSpecifications.withFilters(
                scopedCompanyId, beneficiaryId, attendanceId, status, issuedFrom, issuedTo
        );
        return prescriptionRepository.findAll(spec, pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public PrescriptionDTO getById(UUID id, JwtPrincipal principal) {
        Prescription prescription = loadWithAccess(id, principal);
        return toDTO(prescription);
    }

    @Transactional
    public PrescriptionDTO create(CreatePrescriptionRequest request, JwtPrincipal principal) {
        assertCanManageCompany(principal, request.companyId());
        User actor = loadUser(principal.userId());
        Company company = companyService.loadProviderCompany(request.companyId());
        Beneficiary beneficiary = loadBeneficiary(request.beneficiaryId());
        Professional professional = loadProfessional(request.professionalId());
        Attendance attendance = loadAttendanceOptional(request.attendanceId(), company.getId());

        Prescription prescription = new Prescription();
        prescription.setCompany(company);
        prescription.setBeneficiary(beneficiary);
        prescription.setProfessional(professional);
        prescription.setAttendance(attendance);
        prescription.setStatus(request.status() != null ? request.status() : PrescriptionStatus.DRAFT);
        prescription.setIssuedAt(request.issuedAt() != null ? request.issuedAt() : Instant.now());
        prescription.setNotes(trimToNull(request.notes()));
        prescription.setCreatedBy(actor);
        prescription.setItems(mapItems(prescription, request.items()));
        prescription = prescriptionRepository.save(prescription);
        return getById(prescription.getId(), principal);
    }

    @Transactional
    public PrescriptionDTO update(UUID id, UpdatePrescriptionRequest request, JwtPrincipal principal) {
        Prescription prescription = loadWithAccess(id, principal);
        Beneficiary beneficiary = loadBeneficiary(request.beneficiaryId());
        Professional professional = loadProfessional(request.professionalId());
        Attendance attendance = loadAttendanceOptional(request.attendanceId(), prescription.getCompany().getId());

        prescription.setBeneficiary(beneficiary);
        prescription.setProfessional(professional);
        prescription.setAttendance(attendance);
        if (request.status() != null) {
            prescription.setStatus(request.status());
        }
        if (request.issuedAt() != null) {
            prescription.setIssuedAt(request.issuedAt());
        }
        prescription.setNotes(trimToNull(request.notes()));
        prescription.getItems().clear();
        prescription.getItems().addAll(mapItems(prescription, request.items()));
        prescriptionRepository.save(prescription);
        return getById(id, principal);
    }

    @Transactional
    public PrescriptionDTO updateStatus(UUID id, UpdatePrescriptionStatusRequest request, JwtPrincipal principal) {
        Prescription prescription = loadWithAccess(id, principal);
        prescription.setStatus(request.status());
        prescriptionRepository.save(prescription);
        return getById(id, principal);
    }

    private Prescription loadWithAccess(UUID id, JwtPrincipal principal) {
        Prescription prescription = prescriptionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", id));
        assertCanManageCompany(principal, prescription.getCompany().getId());
        return prescription;
    }

    private void assertCanManageCompany(JwtPrincipal principal, UUID companyId) {
        if (principal.role() == UserRole.OPERATOR) {
            return;
        }
        if (principal.role() == UserRole.PROVIDER && principal.companyId().equals(companyId)) {
            return;
        }
        if (principal.role() == UserRole.PROVIDER && SecurityUtils.hasPermission(
                com.neat.sgcbackofficebackend.security.PermissionCodes.CREATE_USER)) {
            companyService.loadProviderCompany(companyId);
            return;
        }
        throw new AccessDeniedException("Cannot manage prescriptions for company: " + companyId);
    }

    private UUID resolveListCompanyScope(JwtPrincipal principal, UUID requestedCompanyId) {
        if (principal.role() == UserRole.OPERATOR) {
            return requestedCompanyId;
        }
        if (principal.role() == UserRole.PROVIDER) {
            if (SecurityUtils.hasPermission(com.neat.sgcbackofficebackend.security.PermissionCodes.CREATE_USER)) {
                return requestedCompanyId;
            }
            return principal.companyId();
        }
        throw new AccessDeniedException("Role not allowed for prescriptions");
    }

    private User loadUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private Beneficiary loadBeneficiary(UUID id) {
        return beneficiaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", id));
    }

    private Professional loadProfessional(UUID id) {
        return professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professional", id));
    }

    private Attendance loadAttendanceOptional(UUID attendanceId, UUID companyId) {
        if (attendanceId == null) {
            return null;
        }
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", attendanceId));
        if (!attendance.getCompany().getId().equals(companyId)) {
            throw new IllegalArgumentException("Attendance does not belong to company: " + companyId);
        }
        return attendance;
    }

    private static List<PrescriptionItem> mapItems(Prescription prescription, List<PrescriptionItemRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("At least one prescription item is required");
        }
        List<PrescriptionItem> items = new ArrayList<>();
        int order = 0;
        for (PrescriptionItemRequest req : requests) {
            PrescriptionItem item = new PrescriptionItem();
            item.setPrescription(prescription);
            item.setMedicationName(req.medicationName().trim());
            item.setDosage(trimToNull(req.dosage()));
            item.setFrequency(trimToNull(req.frequency()));
            item.setDurationDays(req.durationDays());
            item.setInstructions(trimToNull(req.instructions()));
            item.setSortOrder(req.sortOrder() != null ? req.sortOrder() : order++);
            items.add(item);
        }
        return items;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private PrescriptionDTO toDTO(Prescription e) {
        List<PrescriptionItemDTO> items = e.getItems() == null ? List.of() : e.getItems().stream()
                .map(i -> new PrescriptionItemDTO(
                        i.getId(),
                        i.getMedicationName(),
                        i.getDosage(),
                        i.getFrequency(),
                        i.getDurationDays(),
                        i.getInstructions(),
                        i.getSortOrder(),
                        i.getCreatedAt()
                ))
                .toList();
        return new PrescriptionDTO(
                e.getId(),
                e.getCompany().getId(),
                e.getCompany().getLegalName(),
                e.getBeneficiary().getId(),
                e.getBeneficiary().getCardNumber(),
                e.getProfessional().getId(),
                e.getProfessional().getName(),
                e.getAttendance() != null ? e.getAttendance().getId() : null,
                e.getStatus(),
                e.getIssuedAt(),
                e.getNotes(),
                e.getCreatedBy().getId(),
                e.getCreatedBy().getName(),
                items,
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
