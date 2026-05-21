package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserPermissionService {

    private final com.neat.sgcbackofficebackend.repository.UserRepository userRepository;

    public UserPermissionService(com.neat.sgcbackofficebackend.repository.UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * União ordenada dos códigos de permissão dos grupos ativos do usuário.
     */
    @Transactional(readOnly = true)
    public List<String> resolvePermissionCodes(User user) {
        if (user == null || user.getId() == null) {
            return List.of();
        }
        return resolvePermissionCodes(user.getId());
    }

    @Transactional(readOnly = true)
    public List<String> resolvePermissionCodes(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
        return userRepository.findActivePermissionCodesByUserId(userId);
    }
}
