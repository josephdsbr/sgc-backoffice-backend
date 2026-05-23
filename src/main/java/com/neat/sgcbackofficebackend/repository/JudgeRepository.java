package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Judge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JudgeRepository extends JpaRepository<Judge, UUID> {

    List<Judge> findByCourt_IdAndActiveTrue(UUID courtId);
}
