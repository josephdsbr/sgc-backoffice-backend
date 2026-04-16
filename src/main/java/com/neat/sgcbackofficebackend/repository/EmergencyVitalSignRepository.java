package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.EmergencyVitalSign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmergencyVitalSignRepository extends JpaRepository<EmergencyVitalSign, UUID> {
    List<EmergencyVitalSign> findByAttendance_IdOrderByMeasuredAtAsc(UUID attendanceId);
}
