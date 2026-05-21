package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AccessGroupAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AccessGroupAuditEventRepository extends JpaRepository<AccessGroupAuditEvent, UUID> {
}
