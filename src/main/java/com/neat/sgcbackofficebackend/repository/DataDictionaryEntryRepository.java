package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.DataDictionaryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DataDictionaryEntryRepository extends JpaRepository<DataDictionaryEntry, UUID> {

    List<DataDictionaryEntry> findByActiveTrueOrderBySortOrderAscCodeAsc();

    List<DataDictionaryEntry> findAllByOrderBySortOrderAscCodeAsc();

    Optional<DataDictionaryEntry> findByCode(String code);
}
