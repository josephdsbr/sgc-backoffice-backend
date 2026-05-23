package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateJudgeRequest;
import com.neat.sgcbackofficebackend.dto.JudgeDTO;
import com.neat.sgcbackofficebackend.dto.UpdateJudgeRequest;
import com.neat.sgcbackofficebackend.entity.Court;
import com.neat.sgcbackofficebackend.entity.Judge;
import com.neat.sgcbackofficebackend.repository.JudgeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class JudgeService {

    private final JudgeRepository judgeRepository;
    private final CourtService courtService;

    public JudgeService(JudgeRepository judgeRepository, CourtService courtService) {
        this.judgeRepository = judgeRepository;
        this.courtService = courtService;
    }

    @Transactional(readOnly = true)
    public Page<JudgeDTO> findAll(Pageable pageable, UUID courtId) {
        if (courtId != null) {
            List<JudgeDTO> list = judgeRepository.findByCourt_IdAndActiveTrue(courtId).stream()
                    .map(this::toDTO)
                    .toList();
            return new PageImpl<>(list, pageable, list.size());
        }
        return judgeRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public JudgeDTO getById(UUID id) {
        return judgeRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Judge", id));
    }

    @Transactional
    public JudgeDTO create(CreateJudgeRequest request) {
        Court court = courtService.loadActive(request.courtId());
        Judge judge = new Judge();
        judge.setCourt(court);
        judge.setName(request.name().trim());
        judge.setRegistryNumber(trimToNull(request.registryNumber()));
        judge.setActive(request.active() == null || request.active());
        return toDTO(judgeRepository.save(judge));
    }

    @Transactional
    public JudgeDTO update(UUID id, UpdateJudgeRequest request) {
        Judge judge = judgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Judge", id));
        judge.setCourt(courtService.loadActive(request.courtId()));
        judge.setName(request.name().trim());
        judge.setRegistryNumber(trimToNull(request.registryNumber()));
        judge.setActive(request.active());
        return toDTO(judgeRepository.save(judge));
    }

    @Transactional(readOnly = true)
    public Judge loadActive(UUID id) {
        Judge judge = judgeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Judge", id));
        if (!judge.isActive()) {
            throw new IllegalArgumentException("Judge is inactive: " + id);
        }
        return judge;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private JudgeDTO toDTO(Judge e) {
        return new JudgeDTO(
                e.getId(),
                e.getCourt().getId(),
                e.getCourt().getName(),
                e.getName(),
                e.getRegistryNumber(),
                e.isActive(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
