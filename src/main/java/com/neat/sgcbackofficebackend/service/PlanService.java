package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.PlanDTO;
import com.neat.sgcbackofficebackend.dto.ProcedureSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Plan;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.repository.PlanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Transactional(readOnly = true)
    public Page<PlanDTO> findAll(Pageable pageable) {
        return planRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public PlanDTO getById(UUID id) {
        return planRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", id));
    }

    private PlanDTO toDTO(Plan e) {
        return new PlanDTO(
                e.getId(),
                e.getName(),
                e.getActive(),
                e.getProcedures().stream()
                        .map(this::toSummary)
                        .collect(Collectors.toList()),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    private ProcedureSummaryDTO toSummary(Procedure p) {
        return new ProcedureSummaryDTO(p.getId(), p.getCode(), p.getType(), p.getName());
    }
}
