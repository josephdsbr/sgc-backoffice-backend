package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.AccessGroup;
import com.neat.sgcbackofficebackend.entity.Permission;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPermissionServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserPermissionService userPermissionService;

    @Test
    void resolvePermissionCodes_unionsDistinctCodesFromActiveGroups() {
        Permission p1 = permission("menu.a", true);
        Permission p2 = permission("menu.b", true);
        Permission inactive = permission("menu.inactive", false);

        AccessGroup g1 = group("G1", true, List.of(p1, p2));
        AccessGroup g2 = group("G2", true, List.of(p2, inactive));
        AccessGroup inactiveGroup = group("G3", false, List.of(permission("menu.x", true)));

        User user = new User();
        user.setAccessGroups(List.of(g1, g2, inactiveGroup));

        List<String> codes = userPermissionService.resolvePermissionCodes(user);

        assertThat(codes).containsExactly("menu.a", "menu.b");
    }

    @Test
    void resolvePermissionCodes_byUserId_loadsFromRepository() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setAccessGroups(List.of(group("G", true, List.of(permission("menu.emergencia", true)))));
        when(userRepository.findByIdWithAccessGroups(userId)).thenReturn(Optional.of(user));

        assertThat(userPermissionService.resolvePermissionCodes(userId))
                .containsExactly("menu.emergencia");
    }

    private static Permission permission(String code, boolean active) {
        Permission p = new Permission();
        p.setCode(code);
        p.setActive(active);
        return p;
    }

    private static AccessGroup group(String name, boolean active, List<Permission> permissions) {
        AccessGroup g = new AccessGroup();
        g.setName(name);
        g.setActive(active);
        g.setPermissions(permissions);
        return g;
    }
}
