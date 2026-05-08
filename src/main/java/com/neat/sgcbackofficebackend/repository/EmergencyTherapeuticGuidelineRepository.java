package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.EmergencyTherapeuticGuideline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EmergencyTherapeuticGuidelineRepository extends JpaRepository<EmergencyTherapeuticGuideline, UUID> {
    List<EmergencyTherapeuticGuideline> findByAttendance_IdOrderByCreatedAtAsc(UUID attendanceId);

    void deleteByAttendance_Id(UUID attendanceId);
}
