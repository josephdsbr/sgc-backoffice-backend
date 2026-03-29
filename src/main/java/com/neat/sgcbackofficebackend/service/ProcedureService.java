package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.repository.ProcedureRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProcedureService {

    private final ProcedureRepository procedureRepository;

    public ProcedureService(ProcedureRepository procedureRepository) {
        this.procedureRepository = procedureRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProcedureDTO> findAll(Pageable pageable) {
        return procedureRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public ProcedureDTO getById(UUID id) {
        return procedureRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Procedure", id));
    }

    private ProcedureDTO toDTO(Procedure e) {
        return new ProcedureDTO(
                e.getId(),
                e.getCode(),
                e.getName(),
                e.getDescription(),
                e.getExpectedApplicationMinutes(),
                e.getValue(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
