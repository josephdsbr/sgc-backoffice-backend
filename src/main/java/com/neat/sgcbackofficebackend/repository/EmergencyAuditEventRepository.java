package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.EmergencyAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmergencyAuditEventRepository extends JpaRepository<EmergencyAuditEvent, UUID> {
    List<EmergencyAuditEvent> findByAttendance_IdOrderByOccurredAtAsc(UUID attendanceId);
}
