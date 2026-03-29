package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.GlossReasonDTO;
import com.neat.sgcbackofficebackend.entity.GlossReason;
import com.neat.sgcbackofficebackend.entity.GlossScope;
import com.neat.sgcbackofficebackend.entity.GlossStage;
import com.neat.sgcbackofficebackend.repository.GlossReasonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GlossReasonService {

    private final GlossReasonRepository glossReasonRepository;

    public GlossReasonService(GlossReasonRepository glossReasonRepository) {
        this.glossReasonRepository = glossReasonRepository;
    }

    @Transactional(readOnly = true)
    public List<GlossReasonDTO> listActiveForStage(GlossStage stage) {
        List<GlossScope> scopes = switch (stage) {
            case START -> List.of(GlossScope.START, GlossScope.BOTH);
            case FINAL -> List.of(GlossScope.FINAL, GlossScope.BOTH);
        };
        return glossReasonRepository.findByActiveTrueAndScopeIn(scopes).stream()
                .map(this::toDto)
                .toList();
    }

    private GlossReasonDTO toDto(GlossReason g) {
        return new GlossReasonDTO(
                g.getId(),
                g.getCode(),
                g.getName(),
                g.getDescription(),
                g.getScope(),
                g.getActive()
        );
    }
}
