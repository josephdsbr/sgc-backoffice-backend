package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.EmergencyAttendance;
import com.neat.sgcbackofficebackend.entity.EmergencyAttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyAttendanceRepository extends JpaRepository<EmergencyAttendance, UUID> {

    Optional<EmergencyAttendance> findByOccurrenceNumber(String occurrenceNumber);

    Page<EmergencyAttendance> findByStatus(EmergencyAttendanceStatus status, Pageable pageable);

    Page<EmergencyAttendance> findByPatientCpf(String patientCpf, Pageable pageable);

    Page<EmergencyAttendance> findByOccurrenceAtBetween(Instant from, Instant to, Pageable pageable);
}
