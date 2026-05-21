package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.PermissionDTO;
import com.neat.sgcbackofficebackend.entity.Permission;
import com.neat.sgcbackofficebackend.repository.PermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Transactional(readOnly = true)
    public List<PermissionDTO> listCatalog() {
        return permissionRepository.findAllByActiveTrueOrderByModuleAscCodeAsc().stream()
                .map(this::toDTO)
                .toList();
    }

    private PermissionDTO toDTO(Permission p) {
        return new PermissionDTO(
                p.getId(),
                p.getCode(),
                p.getDescription(),
                p.getModule(),
                p.isActive()
        );
    }
}
