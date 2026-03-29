package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Injunction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InjunctionRepository extends JpaRepository<Injunction, UUID> {

    Optional<Injunction> findByInjunctionNumber(String injunctionNumber);

    List<Injunction> findByBeneficiary_Id(UUID beneficiaryId);

    List<Injunction> findByActiveTrue();
}
