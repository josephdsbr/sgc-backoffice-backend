package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Attendance;
import com.neat.sgcbackofficebackend.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<Attendance, UUID>, JpaSpecificationExecutor<Attendance> {

    boolean existsByProfessionalIdAndStatus(UUID professionalId, AttendanceStatus status);

    boolean existsByBeneficiary_IdAndStatus(UUID beneficiaryId, AttendanceStatus status);

    Optional<Attendance> findFirstByProfessional_IdAndStatusOrderByStartedAtDesc(
            UUID professionalId, AttendanceStatus status);

    Optional<Attendance> findFirstByBeneficiary_IdAndStatusOrderByStartedAtDesc(
            UUID beneficiaryId, AttendanceStatus status);

    Page<Attendance> findByCompany_Id(UUID companyId, Pageable pageable);

    Page<Attendance> findByStatus(AttendanceStatus status, Pageable pageable);

    Page<Attendance> findByCompany_IdAndStatus(UUID companyId, AttendanceStatus status, Pageable pageable);
}
