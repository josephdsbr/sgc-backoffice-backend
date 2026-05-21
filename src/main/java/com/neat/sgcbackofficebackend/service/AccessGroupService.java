package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AccessGroupDTO;
import com.neat.sgcbackofficebackend.dto.CreateAccessGroupRequest;
import com.neat.sgcbackofficebackend.dto.UpdateAccessGroupRequest;
import com.neat.sgcbackofficebackend.entity.AccessGroup;
import com.neat.sgcbackofficebackend.entity.AccessGroupAuditAction;
import com.neat.sgcbackofficebackend.entity.AccessGroupAuditEvent;
import com.neat.sgcbackofficebackend.entity.Permission;
import com.neat.sgcbackofficebackend.repository.AccessGroupAuditEventRepository;
import com.neat.sgcbackofficebackend.repository.AccessGroupRepository;
import com.neat.sgcbackofficebackend.repository.PermissionRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AccessGroupService {

    private final AccessGroupRepository accessGroupRepository;
    private final PermissionRepository permissionRepository;
    private final AccessGroupAuditEventRepository auditEventRepository;
    private final UserRepository userRepository;

    public AccessGroupService(
            AccessGroupRepository accessGroupRepository,
            PermissionRepository permissionRepository,
            AccessGroupAuditEventRepository auditEventRepository,
            UserRepository userRepository
    ) {
        this.accessGroupRepository = accessGroupRepository;
        this.permissionRepository = permissionRepository;
        this.auditEventRepository = auditEventRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<AccessGroupDTO> findAll(Pageable pageable) {
        return accessGroupRepository.findAll(pageable).map(this::toDTOWithoutFetch);
    }

    @Transactional(readOnly = true)
    public AccessGroupDTO getById(UUID id) {
        AccessGroup group = accessGroupRepository.findByIdWithPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccessGroup", id));
        return toDTO(group);
    }

    @Transactional
    public AccessGroupDTO create(CreateAccessGroupRequest request, JwtPrincipal actor) {
        if (accessGroupRepository.existsByName(request.name().trim())) {
            throw new IllegalArgumentException("Access group name already in use: " + request.name());
        }
        AccessGroup group = new AccessGroup();
        group.setName(request.name().trim());
        group.setOperator(Boolean.TRUE.equals(request.operator()));
        group.setActive(request.active() == null || request.active());
        group.setPermissions(resolvePermissionsOrThrow(request.permissionCodes()));
        group = accessGroupRepository.save(group);
        recordAudit(group, actor, AccessGroupAuditAction.CREATED, "Group created");
        return getById(group.getId());
    }

    @Transactional
    public AccessGroupDTO update(UUID id, UpdateAccessGroupRequest request, JwtPrincipal actor) {
        AccessGroup group = accessGroupRepository.findByIdWithPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccessGroup", id));
        String trimmedName = request.name().trim();
        if (accessGroupRepository.existsByNameAndIdNot(trimmedName, id)) {
            throw new IllegalArgumentException("Access group name already in use: " + trimmedName);
        }
        boolean wasActive = group.isActive();
        List<String> beforeCodes = permissionCodesOf(group);

        group.setName(trimmedName);
        group.setOperator(Boolean.TRUE.equals(request.operator()));
        group.setActive(Boolean.TRUE.equals(request.active()));
        List<Permission> newPermissions = resolvePermissionsOrThrow(request.permissionCodes());
        boolean permissionsChanged = !new HashSet<>(beforeCodes).equals(new HashSet<>(permissionCodesOf(newPermissions)));
        group.setPermissions(newPermissions);
        accessGroupRepository.save(group);

        recordAudit(group, actor, AccessGroupAuditAction.UPDATED, "Group updated");
        if (!wasActive && group.isActive()) {
            recordAudit(group, actor, AccessGroupAuditAction.REACTIVATED, "Group reactivated");
        }
        if (permissionsChanged) {
            recordAudit(group, actor, AccessGroupAuditAction.PERMISSIONS_CHANGED, "Permissions updated");
        }
        return getById(id);
    }

    @Transactional
    public AccessGroupDTO deactivate(UUID id, JwtPrincipal actor) {
        AccessGroup group = accessGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccessGroup", id));
        if (!group.isActive()) {
            return getById(id);
        }
        group.setActive(false);
        accessGroupRepository.save(group);
        recordAudit(group, actor, AccessGroupAuditAction.DEACTIVATED, "Group deactivated (soft delete)");
        return getById(id);
    }

    @Transactional(readOnly = true)
    public List<AccessGroup> resolveActiveGroupsOrThrow(List<UUID> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return List.of();
        }
        List<UUID> distinct = groupIds.stream().distinct().toList();
        List<AccessGroup> found = accessGroupRepository.findAllByIdInWithPermissions(distinct);
        if (found.size() != distinct.size()) {
            Set<UUID> foundIds = found.stream().map(AccessGroup::getId).collect(Collectors.toSet());
            List<UUID> missing = distinct.stream().filter(gid -> !foundIds.contains(gid)).toList();
            throw new RbacValidationException("Unknown access group ids: " + missing);
        }
        for (AccessGroup group : found) {
            if (!group.isActive()) {
                throw new RbacValidationException("Access group is inactive: " + group.getName());
            }
        }
        return found;
    }

    private List<Permission> resolvePermissionsOrThrow(List<String> permissionCodes) {
        if (permissionCodes == null || permissionCodes.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> distinct = permissionCodes.stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
        List<Permission> found = permissionRepository.findByCodeIn(distinct);
        if (found.size() != distinct.size()) {
            Set<String> foundCodes = found.stream().map(Permission::getCode).collect(Collectors.toSet());
            List<String> missing = distinct.stream().filter(c -> !foundCodes.contains(c)).toList();
            throw new RbacValidationException("Unknown permission codes: " + String.join(", ", missing));
        }
        for (Permission p : found) {
            if (!p.isActive()) {
                throw new RbacValidationException("Permission is inactive: " + p.getCode());
            }
        }
        return found;
    }

    private void recordAudit(AccessGroup group, JwtPrincipal actor, AccessGroupAuditAction action, String summary) {
        AccessGroupAuditEvent event = new AccessGroupAuditEvent();
        event.setAccessGroup(group);
        if (actor != null) {
            userRepository.findById(actor.userId()).ifPresent(event::setUser);
        }
        event.setAction(action);
        event.setSummary(summary);
        auditEventRepository.save(event);
    }

    private AccessGroupDTO toDTO(AccessGroup group) {
        return new AccessGroupDTO(
                group.getId(),
                group.getName(),
                group.isOperator(),
                group.isActive(),
                permissionCodesOf(group),
                group.getCreatedAt(),
                group.getUpdatedAt()
        );
    }

    private AccessGroupDTO toDTOWithoutFetch(AccessGroup group) {
        return accessGroupRepository.findByIdWithPermissions(group.getId())
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("AccessGroup", group.getId()));
    }

    private static List<String> permissionCodesOf(AccessGroup group) {
        return permissionCodesOf(group.getPermissions());
    }

    private static List<String> permissionCodesOf(List<Permission> permissions) {
        if (permissions == null) {
            return List.of();
        }
        return permissions.stream()
                .map(Permission::getCode)
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
