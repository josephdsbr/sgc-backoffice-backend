package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.GeoPayload;
import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import com.neat.sgcbackofficebackend.entity.AttendanceType;
import com.neat.sgcbackofficebackend.entity.AttendanceValidationEvent;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorSetting;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.entity.UserRole;
import com.neat.sgcbackofficebackend.entity.ValidationPhase;
import com.neat.sgcbackofficebackend.repository.AttendanceGeoEventRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceGlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.AttendancePhotoRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceRepository;
import com.neat.sgcbackofficebackend.repository.AttendanceValidationEventRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import com.neat.sgcbackofficebackend.repository.ConfigIndicatorSettingRepository;
import com.neat.sgcbackofficebackend.repository.GlossReasonRepository;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import com.neat.sgcbackofficebackend.repository.ProfessionalRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock private AttendanceRepository attendanceRepository;
    @Mock private BeneficiaryRepository beneficiaryRepository;
    @Mock private ProfessionalRepository professionalRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private InjunctionRepository injunctionRepository;
    @Mock private UserRepository userRepository;
    @Mock private AttendanceGeoEventRepository attendanceGeoEventRepository;
    @Mock private AttendanceGlossReasonRepository attendanceGlossReasonRepository;
    @Mock private GlossReasonRepository glossReasonRepository;
    @Mock private AttendancePhotoRepository attendancePhotoRepository;
    @Mock private GeoEnrichmentService geoEnrichmentService;
    @Mock private ConfigIndicatorSettingRepository configIndicatorSettingRepository;
    @Mock private AttendanceValidationEventRepository attendanceValidationEventRepository;

    private AttendanceService attendanceService;

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        UUID companyIdForCtx = UUID.randomUUID();
        JwtPrincipal ctxPrincipal = new JwtPrincipal(UUID.randomUUID(), "test", companyIdForCtx, UserRole.PROVIDER, List.of());
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                ctxPrincipal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_PROVIDER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        attendanceService = new AttendanceService(
                attendanceRepository,
                beneficiaryRepository,
                professionalRepository,
                companyRepository,
                injunctionRepository,
                userRepository,
                attendanceGeoEventRepository,
                attendanceGlossReasonRepository,
                glossReasonRepository,
                attendancePhotoRepository,
                geoEnrichmentService,
                configIndicatorSettingRepository,
                attendanceValidationEventRepository
        );
    }

    @Test
    void create_blocksWhenProfessionalInProgressAndIndicatorBlock_persistsValidationEvent() {
        UUID companyId = ((JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).companyId();
        UUID benId = UUID.randomUUID();
        UUID profId = UUID.randomUUID();
        JwtPrincipal principal = new JwtPrincipal(UUID.randomUUID(), "u1", companyId, UserRole.PROVIDER, List.of());

        Company company = mock(Company.class);
        when(company.getId()).thenReturn(companyId);
        Professional professional = mock(Professional.class);
        when(professional.getId()).thenReturn(profId);
        when(professional.getCompany()).thenReturn(company);
        Beneficiary beneficiary = mock(Beneficiary.class);
        when(beneficiary.getId()).thenReturn(benId);
        User user = mock(User.class);

        when(beneficiaryRepository.findById(benId)).thenReturn(Optional.of(beneficiary));
        when(professionalRepository.findById(profId)).thenReturn(Optional.of(professional));
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        when(userRepository.findById(principal.userId())).thenReturn(Optional.of(user));

        AtomicReference<Attendance> saved = new AtomicReference<>();
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            saved.set(a);
            return a;
        });

        when(attendanceRepository.existsByProfessionalIdAndStatus(profId, AttendanceStatus.IN_PROGRESS)).thenReturn(true);
        Attendance other = mock(Attendance.class);
        when(other.getId()).thenReturn(UUID.randomUUID());
        when(attendanceRepository.findFirstByProfessional_IdAndStatusOrderByStartedAtDesc(profId, AttendanceStatus.IN_PROGRESS))
                .thenReturn(Optional.of(other));

        ConfigIndicatorSetting setting = mock(ConfigIndicatorSetting.class);
        when(setting.getActive()).thenReturn(true);
        when(setting.getValueCode()).thenReturn(ConfigIndicatorAction.BLOCK);
        when(configIndicatorSettingRepository.findByIndicator(ConfigIndicator.PROFESSIONAL_IN_PROGRESS_CONFLICT))
                .thenReturn(Optional.of(setting));

        UUID validationEventId = UUID.randomUUID();
        AttendanceValidationEvent savedEvent = mock(AttendanceValidationEvent.class);
        when(savedEvent.getId()).thenReturn(validationEventId);
        when(attendanceValidationEventRepository.save(any(AttendanceValidationEvent.class))).thenReturn(savedEvent);

        CreateAttendanceRequest req = new CreateAttendanceRequest(
                benId, profId, companyId, AttendanceType.OPERATOR, null, true, "loc", null, new GeoPayload(null, null)
        );

        assertThatThrownBy(() -> attendanceService.create(req, principal, "127.0.0.1"))
                .isInstanceOf(ProfessionalAlreadyInProgressException.class)
                .satisfies(ex -> assertThat(((ProfessionalAlreadyInProgressException) ex).getValidationEventId())
                        .isEqualTo(validationEventId));

        verify(attendanceRepository).save(any(Attendance.class));
        verify(attendanceValidationEventRepository).save(any(AttendanceValidationEvent.class));
    }

    @Test
    void create_informsWhenProfessionalInProgressAndIndicatorInform_continuesAndPersistsEvent() {
        UUID companyId = ((JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).companyId();
        UUID benId = UUID.randomUUID();
        UUID profId = UUID.randomUUID();
        JwtPrincipal principal = new JwtPrincipal(UUID.randomUUID(), "u1", companyId, UserRole.PROVIDER, List.of());

        Company company = mock(Company.class);
        when(company.getId()).thenReturn(companyId);
        Professional professional = mock(Professional.class);
        when(professional.getId()).thenReturn(profId);
        when(professional.getCompany()).thenReturn(company);
        Beneficiary beneficiary = mock(Beneficiary.class);
        when(beneficiary.getId()).thenReturn(benId);
        when(beneficiary.getResponsibleName()).thenReturn(null);
        when(beneficiary.getCardNumber()).thenReturn("CARD");
        when(beneficiary.getCpf()).thenReturn("12345678901");
        User user = mock(User.class);

        when(beneficiaryRepository.findById(benId)).thenReturn(Optional.of(beneficiary));
        when(professionalRepository.findById(profId)).thenReturn(Optional.of(professional));
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company));
        when(userRepository.findById(principal.userId())).thenReturn(Optional.of(user));

        AtomicReference<Attendance> saved = new AtomicReference<>();
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(inv -> {
            Attendance a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            saved.set(a);
            return a;
        });

        when(attendanceRepository.existsByProfessionalIdAndStatus(profId, AttendanceStatus.IN_PROGRESS)).thenReturn(true);
        when(attendanceRepository.existsByBeneficiary_IdAndStatus(benId, AttendanceStatus.IN_PROGRESS)).thenReturn(false);
        Attendance other = mock(Attendance.class);
        UUID otherAttendanceId = UUID.randomUUID();
        when(other.getId()).thenReturn(otherAttendanceId);
        when(attendanceRepository.findFirstByProfessional_IdAndStatusOrderByStartedAtDesc(profId, AttendanceStatus.IN_PROGRESS))
                .thenReturn(Optional.of(other));

        ConfigIndicatorSetting setting = mock(ConfigIndicatorSetting.class);
        when(setting.getActive()).thenReturn(true);
        when(setting.getValueCode()).thenReturn(ConfigIndicatorAction.INFORM);
        when(configIndicatorSettingRepository.findByIndicator(ConfigIndicator.PROFESSIONAL_IN_PROGRESS_CONFLICT))
                .thenReturn(Optional.of(setting));

        AttendanceValidationEvent savedEvent = mock(AttendanceValidationEvent.class);
        when(attendanceValidationEventRepository.save(any(AttendanceValidationEvent.class))).thenReturn(savedEvent);

        when(attendanceRepository.findById(any(UUID.class))).thenAnswer(inv -> {
            UUID id = inv.getArgument(0);
            Attendance a = saved.get();
            return a != null && id.equals(a.getId()) ? Optional.of(a) : Optional.empty();
        });
        when(attendanceGeoEventRepository.findByAttendance_IdOrderByCapturedAtAsc(any())).thenReturn(List.of());
        when(attendanceGlossReasonRepository.findByAttendance_Id(any())).thenReturn(List.of());

        AttendanceValidationEvent ve = mock(AttendanceValidationEvent.class);
        when(ve.getId()).thenReturn(UUID.randomUUID());
        when(ve.getPhase()).thenReturn(ValidationPhase.CREATE);
        when(ve.getIndicator()).thenReturn(ConfigIndicator.PROFESSIONAL_IN_PROGRESS_CONFLICT);
        when(ve.getOutcome()).thenReturn(ConfigIndicatorAction.INFORM);
        when(ve.getRelatedAttendance()).thenReturn(null);
        when(ve.getDetails()).thenReturn("relatedAttendanceId=" + otherAttendanceId);
        when(ve.getOccurredAt()).thenReturn(Instant.parse("2026-01-01T12:00:00Z"));
        when(attendanceValidationEventRepository.findByAttendance_IdOrderByOccurredAtAsc(any())).thenReturn(List.of(ve));
        when(attendancePhotoRepository.findPhotoMetadataByAttendanceId(any())).thenReturn(List.of());

        CreateAttendanceRequest req = new CreateAttendanceRequest(
                benId, profId, companyId, AttendanceType.HOMECARE, null, true, "loc", null, new GeoPayload(null, null)
        );

        assertThat(attendanceService.create(req, principal, "127.0.0.1").validationEvents()).hasSize(1);
        assertThat(saved.get().getAttendanceType()).isEqualTo(AttendanceType.HOMECARE);

        verify(attendanceValidationEventRepository).save(any(AttendanceValidationEvent.class));
        verify(attendanceGeoEventRepository).save(any());
    }

    @Test
    void create_injunctionTypeWithoutInjunctionId_throwsValidationException() {
        UUID companyId = ((JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).companyId();
        JwtPrincipal principal = new JwtPrincipal(UUID.randomUUID(), "u1", companyId, UserRole.PROVIDER, List.of());

        CreateAttendanceRequest req = new CreateAttendanceRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                companyId,
                AttendanceType.INJUNCTION,
                null,
                true,
                null,
                null,
                null
        );

        assertThatThrownBy(() -> attendanceService.create(req, principal, "127.0.0.1"))
                .isInstanceOf(AttendanceValidationException.class)
                .hasMessageContaining("injunctionId");
    }
}
