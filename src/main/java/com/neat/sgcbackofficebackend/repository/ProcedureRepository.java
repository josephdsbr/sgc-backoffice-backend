package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProcedureRepository extends JpaRepository<Procedure, UUID>, JpaSpecificationExecutor<Procedure> {

    @Query("SELECT p FROM Procedure p JOIN p.plans pl WHERE pl.id = :planId")
    List<Procedure> findByPlanId(@Param("planId") UUID planId);

    boolean existsByCodeAndIdNot(String code, UUID id);

    boolean existsByCode(String code);
}
