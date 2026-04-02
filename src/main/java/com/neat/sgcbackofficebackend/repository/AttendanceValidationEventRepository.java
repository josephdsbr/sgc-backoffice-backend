package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AttendanceValidationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AttendanceValidationEventRepository extends JpaRepository<AttendanceValidationEvent, UUID> {

    List<AttendanceValidationEvent> findByAttendance_IdOrderByOccurredAtAsc(UUID attendanceId);
}
