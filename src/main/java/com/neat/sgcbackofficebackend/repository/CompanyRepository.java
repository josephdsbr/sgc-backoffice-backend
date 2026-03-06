package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.CompanyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

    Optional<Company> findByTaxId(String taxId);

    List<Company> findByActiveTrue();

    List<Company> findByCompanyType(CompanyType companyType);
}
