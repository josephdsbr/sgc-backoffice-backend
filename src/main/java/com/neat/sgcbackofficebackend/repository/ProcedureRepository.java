package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProcedureRepository extends JpaRepository<Procedure, UUID> {

    @Query("SELECT p FROM Procedure p JOIN p.plans pl WHERE pl.id = :planId")
    List<Procedure> findByPlanId(@Param("planId") UUID planId);
}
