package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.DataDictionaryTranslation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DataDictionaryTranslationRepository extends JpaRepository<DataDictionaryTranslation, UUID> {

    List<DataDictionaryTranslation> findByEntry_IdInAndLocaleIn(Collection<UUID> entryIds, Collection<String> locales);

    List<DataDictionaryTranslation> findByEntry_IdInOrderByEntry_CodeAscLocaleAsc(Collection<UUID> entryIds);

    List<DataDictionaryTranslation> findByEntry_IdOrderByLocaleAsc(UUID entryId);

    Optional<DataDictionaryTranslation> findByEntry_CodeAndLocale(String entryCode, String locale);

    Optional<DataDictionaryTranslation> findByEntry_IdAndLocale(UUID entryId, String locale);
}
