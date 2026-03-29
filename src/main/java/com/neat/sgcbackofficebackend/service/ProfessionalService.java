package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ProfessionalSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.repository.ProfessionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProfessionalService {

    private final ProfessionalRepository professionalRepository;

    public ProfessionalService(ProfessionalRepository professionalRepository) {
        this.professionalRepository = professionalRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfessionalSummaryDTO> listByCompany(UUID companyId) {
        return professionalRepository.findByCompany_Id(companyId).stream()
                .map(this::toSummary)
                .toList();
    }

    private ProfessionalSummaryDTO toSummary(Professional p) {
        return new ProfessionalSummaryDTO(
                p.getId(),
                p.getName(),
                p.getCrm(),
                p.getEmail(),
                p.getCompany().getId()
        );
    }
}
