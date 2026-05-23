package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Injunction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InjunctionRepository extends JpaRepository<Injunction, UUID>, JpaSpecificationExecutor<Injunction> {

    Optional<Injunction> findByInjunctionNumber(String injunctionNumber);

    boolean existsByInjunctionNumberAndIdNot(String injunctionNumber, UUID id);

    boolean existsByInjunctionNumber(String injunctionNumber);

    List<Injunction> findByBeneficiary_Id(UUID beneficiaryId);

    List<Injunction> findByActiveTrue();

    @Query("""
            SELECT DISTINCT i FROM Injunction i
            JOIN FETCH i.beneficiary
            JOIN FETCH i.professional
            JOIN FETCH i.procedure
            LEFT JOIN FETCH i.district
            LEFT JOIN FETCH i.court
            LEFT JOIN FETCH i.judge
            WHERE i.id = :id
            """)
    Optional<Injunction> findByIdWithDetails(@Param("id") UUID id);
}
