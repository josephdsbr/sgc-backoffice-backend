package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Prescription;
import com.neat.sgcbackofficebackend.entity.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PrescriptionRepository extends JpaRepository<Prescription, UUID>, JpaSpecificationExecutor<Prescription> {

    @Query("""
            SELECT DISTINCT p FROM Prescription p
            LEFT JOIN FETCH p.items
            LEFT JOIN FETCH p.beneficiary
            LEFT JOIN FETCH p.professional
            LEFT JOIN FETCH p.company
            LEFT JOIN FETCH p.attendance
            WHERE p.id = :id
            """)
    Optional<Prescription> findByIdWithDetails(@Param("id") UUID id);
}
