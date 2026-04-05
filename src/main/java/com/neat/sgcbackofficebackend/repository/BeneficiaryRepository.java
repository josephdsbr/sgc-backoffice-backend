package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, UUID>, JpaSpecificationExecutor<Beneficiary> {

    Optional<Beneficiary> findByCpf(String cpf);

    List<Beneficiary> findByActiveTrue();

    List<Beneficiary> findByCardNumber(String cardNumber);

    java.util.Optional<Beneficiary> findFirstByCardNumber(String cardNumber);

    List<Beneficiary> findByPlan_Id(UUID planId);
}
