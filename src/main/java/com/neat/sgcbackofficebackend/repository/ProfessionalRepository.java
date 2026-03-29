package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Professional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProfessionalRepository extends JpaRepository<Professional, UUID> {

    List<Professional> findByCompany_Id(UUID companyId);
}
