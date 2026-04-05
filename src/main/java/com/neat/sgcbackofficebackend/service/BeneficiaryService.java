package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryWithInjunctionsDTO;
import com.neat.sgcbackofficebackend.dto.InjunctionSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiarySpecifications;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final InjunctionRepository injunctionRepository;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository, InjunctionRepository injunctionRepository) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.injunctionRepository = injunctionRepository;
    }

    @Transactional(readOnly = true)
    public Page<BeneficiaryDTO> findAll(
            Pageable pageable,
            String cpf,
            String nome,
            Boolean ativo,
            String carteira,
            String responsibleCpf
    ) {
        String cpfDigits = digitsOnlyOrNull(cpf);
        String responsibleCpfDigits = digitsOnlyOrNull(responsibleCpf);
        Specification<Beneficiary> spec = BeneficiarySpecifications.withFilters(
                cpfDigits,
                nome,
                ativo,
                carteira,
                responsibleCpfDigits
        );
        return beneficiaryRepository.findAll(spec, pageable).map(this::toDTO);
    }

    private static String digitsOnlyOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String digits = value.replaceAll("\\D", "");
        return digits.isEmpty() ? null : digits;
    }

    @Transactional(readOnly = true)
    public BeneficiaryDTO getById(UUID id) {
        return beneficiaryRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", id));
    }

    @Transactional(readOnly = true)
    public BeneficiaryWithInjunctionsDTO getByCardNumber(String cardNumber) {
        Beneficiary beneficiary = beneficiaryRepository.findFirstByCardNumber(cardNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", cardNumber));
        List<Injunction> injunctions = injunctionRepository.findByBeneficiary_Id(beneficiary.getId());
        return new BeneficiaryWithInjunctionsDTO(
                toDTO(beneficiary),
                injunctions.stream().map(this::toInjunctionSummaryDTO).toList()
        );
    }

    private InjunctionSummaryDTO toInjunctionSummaryDTO(Injunction e) {
        return new InjunctionSummaryDTO(
                e.getId(),
                e.getInjunctionNumber(),
                e.getEmissionDate(),
                e.getActive(),
                e.getProfessional().getId(),
                e.getProfessional().getName(),
                e.getProcedure().getId(),
                e.getProcedure().getCode(),
                e.getProcedure().getName(),
                e.getInjunctionText(),
                e.getSessionQuantity(),
                e.getFrequencyDetermined(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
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
