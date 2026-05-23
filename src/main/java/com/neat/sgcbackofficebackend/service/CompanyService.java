package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.CompanyByCnpjDTO;
import com.neat.sgcbackofficebackend.dto.CompanyDTO;
import com.neat.sgcbackofficebackend.dto.CreateCompanyRequest;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.CompanyType;
import com.neat.sgcbackofficebackend.repository.AddressRepository;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CompanyService {

    private static final Logger log = LoggerFactory.getLogger(CompanyService.class);

    private final CompanyRepository companyRepository;
    private final AddressRepository addressRepository;

    public CompanyService(CompanyRepository companyRepository, AddressRepository addressRepository) {
        this.companyRepository = companyRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public Page<CompanyDTO> findAll(Pageable pageable) {
        return companyRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public CompanyDTO getById(UUID id) {
        return companyRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));
    }

    @Transactional(readOnly = true)
    public CompanyByCnpjDTO getByCnpj(String cnpj) {
        return companyRepository.findByCnpj(normalizeCnpj(cnpj))
                .map(this::toByCnpjDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Company", cnpj));
    }

    @Transactional
    public CompanyDTO createProviderCompany(CreateCompanyRequest request) {
        String cnpj = normalizeCnpj(request.cnpj());
        if (companyRepository.findByCnpj(cnpj).isPresent()) {
            throw new IllegalArgumentException("CNPJ already registered: " + cnpj);
        }
        Company company = new Company();
        company.setCompanyType(CompanyType.PROVIDER);
        company.setCnpj(cnpj);
        company.setLegalName(request.legalName().trim());
        company.setTradeName(trimToNull(request.tradeName()));
        company.setEmail(trimToNull(request.email()));
        company.setWebsite(trimToNull(request.website()));
        company.setPrimaryPhone(trimToNull(request.primaryPhone()));
        company.setSecondaryPhone(trimToNull(request.secondaryPhone()));
        company.setActive(request.active() == null || request.active());
        if (request.address() != null) {
            company.setAddress(persistAddress(request.address()));
        }
        company = companyRepository.save(company);
        log.info("CompanyService.createProviderCompany - info - Provider company created: id={}, cnpj={}",
                company.getId(), company.getCnpj());
        return toDTO(company);
    }

    @Transactional(readOnly = true)
    public Company loadProviderCompany(UUID id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));
        if (company.getCompanyType() != CompanyType.PROVIDER) {
            throw new IllegalArgumentException("Company is not a provider: " + id);
        }
        return company;
    }

    private static String normalizeCnpj(String raw) {
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() != 14) {
            throw new IllegalArgumentException("CNPJ deve conter 14 dígitos");
        }
        return digits;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }

    private Address persistAddress(com.neat.sgcbackofficebackend.dto.CreateAddressRequest req) {
        Address a = new Address();
        a.setPostalCode(req.postalCode().trim());
        a.setStreet(req.street().trim());
        a.setNumber(req.number().trim());
        a.setNeighborhood(req.neighborhood().trim());
        a.setCity(req.city().trim());
        a.setCountry(req.country().trim());
        return addressRepository.save(a);
    }

    private CompanyByCnpjDTO toByCnpjDTO(Company e) {
        return new CompanyByCnpjDTO(
                e.getId(),
                e.getCompanyType(),
                e.getLegalName(),
                e.getActive()
        );
    }

    private CompanyDTO toDTO(Company e) {
        return new CompanyDTO(
                e.getId(),
                e.getCompanyType(),
                e.getCnpj(),
                e.getLegalName(),
                e.getTradeName(),
                e.getEmail(),
                e.getWebsite(),
                e.getPrimaryPhone(),
                e.getSecondaryPhone(),
                e.getActive(),
                e.getAddress() != null ? toAddressDTO(e.getAddress()) : null,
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
