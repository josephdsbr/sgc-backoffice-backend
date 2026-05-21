package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryDTO;
import com.neat.sgcbackofficebackend.dto.BeneficiaryWithInjunctionsDTO;
import com.neat.sgcbackofficebackend.dto.CreateAddressRequest;
import com.neat.sgcbackofficebackend.dto.CreateBeneficiaryRequest;
import com.neat.sgcbackofficebackend.dto.InjunctionSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.entity.Plan;
import com.neat.sgcbackofficebackend.repository.AddressRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.BeneficiarySpecifications;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import com.neat.sgcbackofficebackend.repository.PlanRepository;
import com.neat.sgcbackofficebackend.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class BeneficiaryService {

    private static final Pattern NON_DIGIT = Pattern.compile("\\D");

    private final BeneficiaryRepository beneficiaryRepository;
    private final InjunctionRepository injunctionRepository;
    private final PlanRepository planRepository;
    private final AddressRepository addressRepository;

    public BeneficiaryService(
            BeneficiaryRepository beneficiaryRepository,
            InjunctionRepository injunctionRepository,
            PlanRepository planRepository,
            AddressRepository addressRepository
    ) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.injunctionRepository = injunctionRepository;
        this.planRepository = planRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional
    public BeneficiaryDTO create(CreateBeneficiaryRequest request) {
        String cpfDigits = normalizeCpfRequired(request.cpf(), "CPF do beneficiário");
        if (beneficiaryRepository.findByCpf(cpfDigits).isPresent()) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        String responsibleCpfDigits = null;
        if (request.responsibleCpf() != null && !request.responsibleCpf().isBlank()) {
            responsibleCpfDigits = normalizeCpfRequired(request.responsibleCpf(), "CPF do responsável");
        }

        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan", request.planId()));

        Address address = addressRepository.save(persistAddress(request.address()));

        Beneficiary b = new Beneficiary();
        b.setPlan(plan);
        b.setActive(request.active());
        b.setCardNumber(request.cardNumber().trim());
        b.setCardValidityDate(request.cardValidityDate());
        b.setAddress(address);
        b.setHomePhone(trimToNull(request.homePhone()));
        b.setMobilePhone(request.mobilePhone().trim());
        b.setRg(trimToNull(request.rg()));
        b.setCpf(cpfDigits);
        b.setEmail(trimToNull(request.email()));
        b.setBirthDate(request.birthDate());
        b.setResponsibleName(trimToNull(request.responsibleName()));
        b.setResponsibleCpf(responsibleCpfDigits);
        b.setResponsibleRg(trimToNull(request.responsibleRg()));

        b = beneficiaryRepository.save(b);
        return toDTO(b);
    }

    private static Address persistAddress(CreateAddressRequest req) {
        Address a = new Address();
        a.setPostalCode(req.postalCode().trim());
        a.setStreet(req.street().trim());
        a.setNumber(req.number().trim());
        a.setNeighborhood(req.neighborhood().trim());
        a.setCity(req.city().trim());
        a.setCountry(req.country().trim());
        return a;
    }

    private static String normalizeCpfRequired(String raw, String fieldLabel) {
        String digits = NON_DIGIT.matcher(raw).replaceAll("");
        if (digits.length() != 11) {
            throw new IllegalArgumentException(fieldLabel + " deve conter 11 dígitos");
        }
        return digits;
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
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
        String normalized = cardNumber != null ? cardNumber.trim() : "";
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("cardNumber is required");
        }
        Beneficiary beneficiary = beneficiaryRepository.findFirstByCardNumber(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary", normalized));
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
