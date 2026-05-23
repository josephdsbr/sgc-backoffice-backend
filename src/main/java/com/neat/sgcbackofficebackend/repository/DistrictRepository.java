package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DistrictRepository extends JpaRepository<District, UUID> {
}
