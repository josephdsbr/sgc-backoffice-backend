package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.GlossReason;
import com.neat.sgcbackofficebackend.entity.GlossScope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GlossReasonRepository extends JpaRepository<GlossReason, UUID> {

    List<GlossReason> findByActiveTrueAndScopeIn(List<GlossScope> scopes);

    Optional<GlossReason> findByCode(String code);
}
