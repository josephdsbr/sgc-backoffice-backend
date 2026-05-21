package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByLogin(String login);

    Optional<User> findByLoginAndCompany_Id(String login, UUID companyId);

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.accessGroups ag
            LEFT JOIN FETCH ag.permissions
            WHERE u.login = :login AND u.company.id = :companyId
            """)
    Optional<User> findByLoginAndCompany_IdWithAccessGroups(@Param("login") String login, @Param("companyId") UUID companyId);

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.accessGroups ag
            LEFT JOIN FETCH ag.permissions
            WHERE u.id = :id
            """)
    Optional<User> findByIdWithAccessGroups(@Param("id") UUID id);

    Optional<User> findByEmail(String email);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);
}
