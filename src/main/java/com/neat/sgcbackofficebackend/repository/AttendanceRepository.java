package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    boolean existsByProfessionalIdAndStatus(UUID professionalId, AttendanceStatus status);

    Page<Attendance> findByCompany_Id(UUID companyId, Pageable pageable);

    Page<Attendance> findByStatus(AttendanceStatus status, Pageable pageable);

    Page<Attendance> findByCompany_IdAndStatus(UUID companyId, AttendanceStatus status, Pageable pageable);
}
