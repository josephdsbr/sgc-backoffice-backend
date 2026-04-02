package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AttendanceGeoEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AttendanceGeoEventRepository extends JpaRepository<AttendanceGeoEvent, UUID> {

    List<AttendanceGeoEvent> findByAttendance_IdOrderByCapturedAtAsc(UUID attendanceId);

    boolean existsByAttendance_IdAndDeviceLatitudeIsNotNullAndDeviceLongitudeIsNotNull(UUID attendanceId);
}
