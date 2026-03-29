package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateAttendanceRequest;
import com.neat.sgcbackofficebackend.dto.GeoPayload;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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

    private AttendanceService attendanceService;

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        UUID companyIdForCtx = UUID.randomUUID();
        JwtPrincipal ctxPrincipal = new JwtPrincipal(UUID.randomUUID(), "test", companyIdForCtx, UserRole.PROVIDER);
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
                geoEnrichmentService
        );
    }

    @Test
    void create_throwsWhenProfessionalAlreadyInProgress() {
        UUID companyId = ((JwtPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).companyId();
        UUID benId = UUID.randomUUID();
        UUID profId = UUID.randomUUID();
        JwtPrincipal principal = new JwtPrincipal(UUID.randomUUID(), "u1", companyId, UserRole.PROVIDER);

        when(attendanceRepository.existsByProfessionalIdAndStatus(profId, AttendanceStatus.IN_PROGRESS)).thenReturn(true);

        CreateAttendanceRequest req = new CreateAttendanceRequest(
                benId, profId, companyId, null, "loc", null, new GeoPayload(null, null)
        );

        assertThatThrownBy(() -> attendanceService.create(req, principal, "127.0.0.1"))
                .isInstanceOf(ProfessionalAlreadyInProgressException.class);

        verify(attendanceRepository, never()).save(any());
    }
}
