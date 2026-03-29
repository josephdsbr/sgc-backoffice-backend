package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AttendanceGlossReason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AttendanceGlossReasonRepository extends JpaRepository<AttendanceGlossReason, UUID> {

    List<AttendanceGlossReason> findByAttendance_Id(UUID attendanceId);
}
