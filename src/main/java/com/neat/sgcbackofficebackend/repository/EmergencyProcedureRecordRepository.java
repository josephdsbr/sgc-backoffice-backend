package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.EmergencyProcedureRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmergencyProcedureRecordRepository extends JpaRepository<EmergencyProcedureRecord, UUID> {
    List<EmergencyProcedureRecord> findByAttendance_IdOrderByCreatedAtAsc(UUID attendanceId);
}
