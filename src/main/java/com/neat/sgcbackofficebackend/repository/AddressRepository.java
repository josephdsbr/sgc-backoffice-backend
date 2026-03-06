package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
}
