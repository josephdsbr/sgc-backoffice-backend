package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByLogin(String login);

    Optional<User> findByLoginAndCompany_Id(String login, UUID companyId);

    @Query("""
            SELECT DISTINCT u FROM User u
            JOIN FETCH u.company c
            LEFT JOIN FETCH c.address
            WHERE u.login = :login AND u.company.id = :companyId
            """)
    Optional<User> findByLoginAndCompany_IdForLogin(@Param("login") String login, @Param("companyId") UUID companyId);

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.accessGroups
            WHERE u.id = :id
            """)
    Optional<User> findByIdWithAccessGroups(@Param("id") UUID id);

    @Query("""
            SELECT DISTINCT p.code FROM User u
            JOIN u.accessGroups ag
            JOIN ag.permissions p
            WHERE u.id = :userId
              AND ag.active = true
              AND p.active = true
              AND p.code IS NOT NULL
            ORDER BY p.code ASC
            """)
    List<String> findActivePermissionCodesByUserId(@Param("userId") UUID userId);

    Optional<User> findByEmail(String email);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);
}
