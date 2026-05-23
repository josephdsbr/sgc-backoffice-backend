package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Court;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CourtRepository extends JpaRepository<Court, UUID> {

    List<Court> findByDistrict_IdAndActiveTrue(UUID districtId);
}
