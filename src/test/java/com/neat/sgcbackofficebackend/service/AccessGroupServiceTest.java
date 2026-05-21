package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateAccessGroupRequest;
import com.neat.sgcbackofficebackend.entity.Permission;
import com.neat.sgcbackofficebackend.repository.AccessGroupAuditEventRepository;
import com.neat.sgcbackofficebackend.repository.AccessGroupRepository;
import com.neat.sgcbackofficebackend.repository.PermissionRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import com.neat.sgcbackofficebackend.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessGroupServiceTest {

    @Mock
    private AccessGroupRepository accessGroupRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private AccessGroupAuditEventRepository auditEventRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccessGroupService accessGroupService;

    @Test
    void create_unknownPermissionCode_throwsRbacValidation() {
        when(accessGroupRepository.existsByName("Test")).thenReturn(false);
        when(permissionRepository.findByCodeIn(List.of("menu.unknown"))).thenReturn(List.of());

        CreateAccessGroupRequest request = new CreateAccessGroupRequest(
                "Test", false, true, List.of("menu.unknown"));

        JwtPrincipal actor = new JwtPrincipal(UUID.randomUUID(), "admin", UUID.randomUUID(), UserRole.OPERATOR, List.of());

        assertThatThrownBy(() -> accessGroupService.create(request, actor))
                .isInstanceOf(RbacValidationException.class)
                .hasMessageContaining("Unknown permission codes");
    }

    @Test
    void resolveActiveGroupsOrThrow_unknownGroupId_throwsRbacValidation() {
        UUID missing = UUID.randomUUID();
        when(accessGroupRepository.findAllByIdInWithPermissions(List.of(missing))).thenReturn(List.of());

        assertThatThrownBy(() -> accessGroupService.resolveActiveGroupsOrThrow(List.of(missing)))
                .isInstanceOf(RbacValidationException.class)
                .hasMessageContaining("Unknown access group ids");
    }
}
