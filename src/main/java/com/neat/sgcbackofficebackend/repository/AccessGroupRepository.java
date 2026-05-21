package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.AccessGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccessGroupRepository extends JpaRepository<AccessGroup, UUID> {

    Optional<AccessGroup> findByName(String name);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, UUID id);

    @Query("""
            SELECT DISTINCT ag FROM AccessGroup ag
            LEFT JOIN FETCH ag.permissions
            WHERE ag.id = :id
            """)
    Optional<AccessGroup> findByIdWithPermissions(@Param("id") UUID id);

    @Query("""
            SELECT DISTINCT ag FROM AccessGroup ag
            LEFT JOIN FETCH ag.permissions
            WHERE ag.id IN :ids
            """)
    List<AccessGroup> findAllByIdInWithPermissions(@Param("ids") Collection<UUID> ids);
}
