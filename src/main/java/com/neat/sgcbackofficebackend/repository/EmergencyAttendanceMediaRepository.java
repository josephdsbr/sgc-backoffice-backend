package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.dto.EmergencyMediaDTO;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendanceMedia;
import com.neat.sgcbackofficebackend.entity.EmergencyMediaMoment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyAttendanceMediaRepository extends JpaRepository<EmergencyAttendanceMedia, UUID> {

    boolean existsByAttendance_IdAndMomentCode(UUID attendanceId, EmergencyMediaMoment momentCode);

    @Query("""
            select new com.neat.sgcbackofficebackend.dto.EmergencyMediaDTO(
                m.id, m.momentCode, m.capturedAt, m.latitude, m.longitude, m.ipAddress,
                m.contentType, m.fileName, m.fileSizeBytes)
            from EmergencyAttendanceMedia m
            where m.attendance.id = :attendanceId
            order by m.capturedAt asc
            """)
    List<EmergencyMediaDTO> findMediaMetadataByAttendanceId(@Param("attendanceId") UUID attendanceId);

    Optional<EmergencyAttendanceMedia> findByIdAndAttendance_Id(UUID id, UUID attendanceId);
}
