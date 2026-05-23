package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateDistrictRequest;
import com.neat.sgcbackofficebackend.dto.DistrictDTO;
import com.neat.sgcbackofficebackend.dto.UpdateDistrictRequest;
import com.neat.sgcbackofficebackend.entity.District;
import com.neat.sgcbackofficebackend.repository.DistrictRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DistrictService {

    private final DistrictRepository districtRepository;

    public DistrictService(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    @Transactional(readOnly = true)
    public Page<DistrictDTO> findAll(Pageable pageable) {
        return districtRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public DistrictDTO getById(UUID id) {
        return districtRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("District", id));
    }

    @Transactional
    public DistrictDTO create(CreateDistrictRequest request) {
        District district = new District();
        district.setName(request.name().trim());
        district.setStateCode(request.stateCode().trim().toUpperCase());
        district.setActive(request.active() == null || request.active());
        return toDTO(districtRepository.save(district));
    }

    @Transactional
    public DistrictDTO update(UUID id, UpdateDistrictRequest request) {
        District district = districtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("District", id));
        district.setName(request.name().trim());
        district.setStateCode(request.stateCode().trim().toUpperCase());
        district.setActive(request.active());
        return toDTO(districtRepository.save(district));
    }

    @Transactional(readOnly = true)
    public District loadActive(UUID id) {
        District district = districtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("District", id));
        if (!district.isActive()) {
            throw new IllegalArgumentException("District is inactive: " + id);
        }
        return district;
    }

    private DistrictDTO toDTO(District e) {
        return new DistrictDTO(e.getId(), e.getName(), e.getStateCode(), e.isActive(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
