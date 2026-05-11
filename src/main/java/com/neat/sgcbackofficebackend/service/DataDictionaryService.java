package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.DataDictionaryDefinitionDTO;
import com.neat.sgcbackofficebackend.dto.DataDictionaryPublicItemDTO;
import com.neat.sgcbackofficebackend.dto.DataDictionaryTranslationDTO;
import com.neat.sgcbackofficebackend.dto.UpsertDataDictionaryTranslationRequest;
import com.neat.sgcbackofficebackend.entity.DataDictionaryEntry;
import com.neat.sgcbackofficebackend.entity.DataDictionaryTranslation;
import com.neat.sgcbackofficebackend.entity.User;
import com.neat.sgcbackofficebackend.repository.DataDictionaryEntryRepository;
import com.neat.sgcbackofficebackend.repository.DataDictionaryTranslationRepository;
import com.neat.sgcbackofficebackend.repository.UserRepository;
import com.neat.sgcbackofficebackend.security.JwtPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DataDictionaryService {
    private static final String CONTEXT_AUTH = "AUTH";
    private static final String CONTEXT_COMMON = "COMMON";

    private final DataDictionaryEntryRepository entryRepository;
    private final DataDictionaryTranslationRepository translationRepository;
    private final UserRepository userRepository;
    private final List<String> configuredFallbackLocales;

    public DataDictionaryService(
            DataDictionaryEntryRepository entryRepository,
            DataDictionaryTranslationRepository translationRepository,
            UserRepository userRepository,
            @Value("${app.data-dictionary.fallback-locales:pt-BR,en-US}") String fallbackLocales
    ) {
        this.entryRepository = entryRepository;
        this.translationRepository = translationRepository;
        this.userRepository = userRepository;
        this.configuredFallbackLocales = parseFallbackLocales(fallbackLocales);
    }

    @Transactional(readOnly = true)
    public List<DataDictionaryPublicItemDTO> getPublicDictionary(String locale) {
        String normalizedLocale = normalizeLocale(locale);
        List<String> candidateLocales = resolveCandidateLocales(normalizedLocale);
        List<DataDictionaryEntry> entries = entryRepository.findByActiveTrueOrderBySortOrderAscCodeAsc();
        if (entries.isEmpty()) {
            return List.of();
        }

        List<UUID> entryIds = entries.stream().map(DataDictionaryEntry::getId).toList();
        List<DataDictionaryTranslation> translations =
                translationRepository.findByEntry_IdInAndLocaleIn(entryIds, candidateLocales);

        Map<UUID, Map<String, DataDictionaryTranslation>> translationByEntry = new LinkedHashMap<>();
        for (DataDictionaryTranslation translation : translations) {
            translationByEntry
                    .computeIfAbsent(translation.getEntry().getId(), ignored -> new LinkedHashMap<>())
                    .put(translation.getLocale(), translation);
        }

        List<DataDictionaryPublicItemDTO> out = new ArrayList<>();
        for (DataDictionaryEntry entry : entries) {
            // Public dictionary is consumed in the login flow; keep only auth/common labels.
            String entryContext = trimToNull(entry.getContext());
            if (entryContext == null) {
                continue;
            }
            String normalizedContext = entryContext.toUpperCase();
            if (!CONTEXT_AUTH.equals(normalizedContext) && !CONTEXT_COMMON.equals(normalizedContext)) {
                continue;
            }
            DataDictionaryTranslation resolved = resolveWithFallback(
                    translationByEntry.getOrDefault(entry.getId(), Map.of()),
                    candidateLocales
            );
            if (resolved == null) {
                continue;
            }
            out.add(new DataDictionaryPublicItemDTO(
                    entry.getCode(),
                    resolved.getName(),
                    resolved.getDescription(),
                    entry.getContext()
            ));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public List<DataDictionaryDefinitionDTO> getDefinitions() {
        List<DataDictionaryEntry> entries = entryRepository.findAllByOrderBySortOrderAscCodeAsc();
        if (entries.isEmpty()) {
            return List.of();
        }

        List<UUID> entryIds = entries.stream().map(DataDictionaryEntry::getId).toList();
        List<DataDictionaryTranslation> translations = translationRepository.findByEntry_IdInOrderByEntry_CodeAscLocaleAsc(entryIds);

        Map<UUID, List<DataDictionaryTranslationDTO>> translationsByEntry = new LinkedHashMap<>();
        for (DataDictionaryTranslation translation : translations) {
            translationsByEntry
                    .computeIfAbsent(translation.getEntry().getId(), ignored -> new ArrayList<>())
                    .add(toTranslationDto(translation));
        }

        return entries.stream()
                .map(entry -> new DataDictionaryDefinitionDTO(
                        entry.getId(),
                        entry.getCode(),
                        entry.getContext(),
                        entry.getSortOrder(),
                        entry.getActive(),
                        entry.getCreatedAt(),
                        entry.getUpdatedAt(),
                        translationsByEntry.getOrDefault(entry.getId(), List.of())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DataDictionaryTranslationDTO> getTranslations(UUID definitionId) {
        ensureDefinitionExists(definitionId);
        return translationRepository.findByEntry_IdOrderByLocaleAsc(definitionId)
                .stream()
                .map(this::toTranslationDto)
                .toList();
    }

    @Transactional
    public DataDictionaryTranslationDTO upsertTranslation(
            String key,
            String locale,
            UpsertDataDictionaryTranslationRequest request,
            JwtPrincipal principal
    ) {
        DataDictionaryEntry entry = entryRepository.findByCode(key)
                .orElseThrow(() -> new ResourceNotFoundException("DataDictionaryEntry", key));
        String normalizedLocale = normalizeLocale(locale);
        User actor = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.userId()));

        DataDictionaryTranslation translation = translationRepository
                .findByEntry_IdAndLocale(entry.getId(), normalizedLocale)
                .orElseGet(() -> {
                    DataDictionaryTranslation created = new DataDictionaryTranslation();
                    created.setEntry(entry);
                    created.setLocale(normalizedLocale);
                    return created;
                });

        translation.setName(request.name().trim());
        translation.setDescription(trimToNull(request.description()));
        translation.setUpdatedBy(actor);
        return toTranslationDto(translationRepository.save(translation));
    }

    private void ensureDefinitionExists(UUID definitionId) {
        if (!entryRepository.existsById(definitionId)) {
            throw new ResourceNotFoundException("DataDictionaryEntry", definitionId);
        }
    }

    private DataDictionaryTranslation resolveWithFallback(
            Map<String, DataDictionaryTranslation> translations,
            List<String> candidateLocales
    ) {
        for (String candidateLocale : candidateLocales) {
            DataDictionaryTranslation match = translations.get(candidateLocale);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private List<String> resolveCandidateLocales(String requestedLocale) {
        LinkedHashSet<String> out = new LinkedHashSet<>();
        out.add(requestedLocale);
        int separator = requestedLocale.indexOf('-');
        if (separator > 0) {
            out.add(requestedLocale.substring(0, separator).toLowerCase());
        }
        out.addAll(configuredFallbackLocales);
        return new ArrayList<>(out);
    }

    private static String normalizeLocale(String locale) {
        String raw = trimToNull(locale);
        if (raw == null) {
            throw new IllegalArgumentException("locale is required");
        }
        String normalized = raw.replace('_', '-');
        String[] parts = normalized.split("-");
        if (parts.length == 0) {
            throw new IllegalArgumentException("Invalid locale");
        }
        String language = parts[0].toLowerCase();
        if (language.isBlank()) {
            throw new IllegalArgumentException("Invalid locale");
        }
        if (parts.length == 1) {
            return language;
        }
        String region = parts[1].toUpperCase();
        if (region.isBlank()) {
            throw new IllegalArgumentException("Invalid locale");
        }
        return language + "-" + region;
    }

    private static List<String> parseFallbackLocales(String fallbackLocales) {
        if (fallbackLocales == null || fallbackLocales.isBlank()) {
            return List.of();
        }
        String[] values = fallbackLocales.split(",");
        List<String> out = new ArrayList<>();
        for (String value : values) {
            String normalized = trimToNull(value);
            if (normalized != null) {
                out.add(normalizeLocale(normalized));
            }
        }
        return out;
    }

    private DataDictionaryTranslationDTO toTranslationDto(DataDictionaryTranslation translation) {
        return new DataDictionaryTranslationDTO(
                translation.getId(),
                translation.getLocale(),
                translation.getName(),
                translation.getDescription(),
                translation.getUpdatedAt(),
                translation.getUpdatedBy() != null ? translation.getUpdatedBy().getId() : null
        );
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
