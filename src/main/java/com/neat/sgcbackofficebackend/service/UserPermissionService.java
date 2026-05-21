package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.entity.AccessGroup;
import com.neat.sgcbackofficebackend.entity.Permission;
import com.neat.sgcbackofficebackend.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
        if (user == null || user.getAccessGroups() == null) {
            return List.of();
        }
        Set<String> codes = new LinkedHashSet<>();
        for (AccessGroup group : user.getAccessGroups()) {
            if (!group.isActive()) {
                continue;
            }
            for (Permission permission : group.getPermissions()) {
                if (permission.isActive() && permission.getCode() != null) {
                    codes.add(permission.getCode());
                }
            }
        }
        return codes.stream().sorted(Comparator.naturalOrder()).toList();
    }

    @Transactional(readOnly = true)
    public List<String> resolvePermissionCodes(UUID userId) {
        return resolvePermissionCodes(
                userRepository.findByIdWithAccessGroups(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", userId))
        );
    }
}
