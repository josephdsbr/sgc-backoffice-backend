package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPermissionServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserPermissionService userPermissionService;

    @Test
    void resolvePermissionCodes_byUserId_queriesRepository() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.findActivePermissionCodesByUserId(userId))
                .thenReturn(List.of("menu.a", "menu.b"));

        assertThat(userPermissionService.resolvePermissionCodes(userId))
                .containsExactly("menu.a", "menu.b");
    }

    @Test
    void resolvePermissionCodes_byUserId_notFound_throws() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> userPermissionService.resolvePermissionCodes(userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void resolvePermissionCodes_byUserEntity_delegatesToUserId() {
        UUID userId = UUID.randomUUID();
        User user = org.mockito.Mockito.mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(userRepository.existsById(userId)).thenReturn(true);
        when(userRepository.findActivePermissionCodesByUserId(userId))
                .thenReturn(List.of("menu.emergencia"));

        assertThat(userPermissionService.resolvePermissionCodes(user))
                .containsExactly("menu.emergencia");
    }

    @Test
    void resolvePermissionCodes_nullUser_returnsEmpty() {
        assertThat(userPermissionService.resolvePermissionCodes((User) null)).isEmpty();
    }
}
