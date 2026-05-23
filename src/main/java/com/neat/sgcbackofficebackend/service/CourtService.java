package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CourtDTO;
import com.neat.sgcbackofficebackend.dto.CreateCourtRequest;
import com.neat.sgcbackofficebackend.dto.UpdateCourtRequest;
import com.neat.sgcbackofficebackend.entity.Court;
import com.neat.sgcbackofficebackend.entity.District;
import com.neat.sgcbackofficebackend.repository.CourtRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CourtService {

    private final CourtRepository courtRepository;
    private final DistrictService districtService;

    public CourtService(CourtRepository courtRepository, DistrictService districtService) {
        this.courtRepository = courtRepository;
        this.districtService = districtService;
    }

    @Transactional(readOnly = true)
    public Page<CourtDTO> findAll(Pageable pageable, UUID districtId) {
        if (districtId != null) {
            return courtRepository.findByDistrict_IdAndActiveTrue(districtId).stream()
                    .map(this::toDTO)
                    .collect(java.util.stream.Collectors.collectingAndThen(
                            java.util.stream.Collectors.toList(),
                            list -> new org.springframework.data.domain.PageImpl<>(list, pageable, list.size())
                    ));
        }
        return courtRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public CourtDTO getById(UUID id) {
        return courtRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Court", id));
    }

    @Transactional
    public CourtDTO create(CreateCourtRequest request) {
        District district = districtService.loadActive(request.districtId());
        Court court = new Court();
        court.setDistrict(district);
        court.setName(request.name().trim());
        court.setCourtNumber(trimToNull(request.courtNumber()));
        court.setActive(request.active() == null || request.active());
        return toDTO(courtRepository.save(court));
    }

    @Transactional
    public CourtDTO update(UUID id, UpdateCourtRequest request) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court", id));
        court.setDistrict(districtService.loadActive(request.districtId()));
        court.setName(request.name().trim());
        court.setCourtNumber(trimToNull(request.courtNumber()));
        court.setActive(request.active());
        return toDTO(courtRepository.save(court));
    }

    @Transactional(readOnly = true)
    public Court loadActive(UUID id) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court", id));
        if (!court.isActive()) {
            throw new IllegalArgumentException("Court is inactive: " + id);
        }
        return court;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private CourtDTO toDTO(Court e) {
        return new CourtDTO(
                e.getId(),
                e.getDistrict().getId(),
                e.getDistrict().getName(),
                e.getName(),
                e.getCourtNumber(),
                e.isActive(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
