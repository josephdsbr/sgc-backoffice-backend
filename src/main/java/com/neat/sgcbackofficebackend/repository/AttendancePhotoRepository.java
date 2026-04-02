package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.dto.AttendancePhotoDTO;
import com.neat.sgcbackofficebackend.entity.AttendancePhoto;
import com.neat.sgcbackofficebackend.entity.PhotoMoment;
import com.neat.sgcbackofficebackend.entity.PhotoSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendancePhotoRepository extends JpaRepository<AttendancePhoto, UUID> {

    boolean existsByAttendance_IdAndSubjectAndMoment(UUID attendanceId, PhotoSubject subject, PhotoMoment moment);

    boolean existsByAttendance_IdAndMomentAndLatitudeIsNotNullAndLongitudeIsNotNull(
            UUID attendanceId, PhotoMoment moment);

    @Query("""
            select new com.neat.sgcbackofficebackend.dto.AttendancePhotoDTO(
                p.id, p.subject, p.moment, p.capturedAt, p.latitude, p.longitude, p.ipAddress,
                p.contentType, p.fileName, p.fileSizeBytes)
            from AttendancePhoto p
            where p.attendance.id = :attendanceId
            order by p.capturedAt asc
            """)
    List<AttendancePhotoDTO> findPhotoMetadataByAttendanceId(@Param("attendanceId") UUID attendanceId);

    Optional<AttendancePhoto> findByIdAndAttendance_Id(UUID id, UUID attendanceId);
}
