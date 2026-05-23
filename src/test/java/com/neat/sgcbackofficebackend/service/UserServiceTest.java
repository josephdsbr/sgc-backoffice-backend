package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.neat.sgcbackofficebackend.repository.CompanyRepository companyRepository;

    @Mock
    private AccessGroupService accessGroupService;

    @Mock
    private CompanyService companyService;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, companyRepository, passwordEncoder, accessGroupService, companyService);
    }

    @Test
    void create_duplicateLogin_throws() {
        when(userRepository.existsByLogin("dup")).thenReturn(true);

        assertThatThrownBy(() -> userService.create("dup", "e@mail.com", "pw", org.mockito.Mockito.mock(Company.class)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Login already in use");
    }

    @Test
    void create_duplicateEmail_throws() {
        when(userRepository.existsByLogin("ok")).thenReturn(false);
        when(userRepository.existsByEmail("taken@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create("ok", "taken@mail.com", "pw", org.mockito.Mockito.mock(Company.class)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already in use");
    }

    @Test
    void create_success_encodesPasswordAndSaves() {
        Company company = org.mockito.Mockito.mock(Company.class);
        when(userRepository.existsByLogin("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("plain")).thenReturn("encoded-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.create("newuser", "new@mail.com", "plain", company);

        verify(passwordEncoder).encode("plain");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getLogin()).isEqualTo("newuser");
        assertThat(captor.getValue().getEmail()).isEqualTo("new@mail.com");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("encoded-hash");
        assertThat(captor.getValue().getCompany()).isSameAs(company);
        assertThat(result.getLogin()).isEqualTo("newuser");
        assertThat(result.getPasswordHash()).isEqualTo("encoded-hash");
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findByIdWithAccessGroups(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
