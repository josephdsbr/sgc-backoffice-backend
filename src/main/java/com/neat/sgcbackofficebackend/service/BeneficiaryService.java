package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
    }

    @Transactional(readOnly = true)
    public Page<BeneficiaryDTO> findAll(Pageable pageable) {
        return beneficiaryRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public BeneficiaryDTO getById(UUID id) {
        return beneficiaryRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", id));
    }

    private BeneficiaryDTO toDTO(Beneficiary e) {
        return new BeneficiaryDTO(
                e.getId(),
                e.getPlan().getId(),
                e.getPlan().getName(),
                e.getActive(),
                e.getCardNumber(),
                e.getCardValidityDate(),
                toAddressDTO(e.getAddress()),
                e.getHomePhone(),
                e.getMobilePhone(),
                e.getRg(),
                e.getCpf(),
                e.getEmail(),
                e.getBirthDate(),
                e.getResponsibleName(),
                e.getResponsibleCpf(),
                e.getResponsibleRg(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    private static AddressDTO toAddressDTO(Address a) {
        return new AddressDTO(
                a.getId(),
                a.getPostalCode(),
                a.getStreet(),
                a.getNumber(),
                a.getNeighborhood(),
                a.getCity(),
                a.getCountry()
        );
    }
}
