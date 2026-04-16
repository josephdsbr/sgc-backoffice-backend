package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<com.neat.sgcbackofficebackend.dto.UserDTO> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public com.neat.sgcbackofficebackend.dto.UserDTO getById(UUID id) {
        return userRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private com.neat.sgcbackofficebackend.dto.UserDTO toDTO(User e) {
        return new com.neat.sgcbackofficebackend.dto.UserDTO(
                e.getId(),
                e.getLogin(),
                e.getName(),
                e.getEmail(),
                e.getCompany().getId(),
                e.getCompany().getLegalName(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    @Transactional
    public User create(String login, String email, String plainPassword, Company company) {
        if (userRepository.existsByLogin(login)) {
            throw new IllegalArgumentException("Login already in use: " + login);
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }
        User user = new User();
        user.setLogin(login);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(plainPassword));
        user.setCompany(company);
        return userRepository.save(user);
    }
}
