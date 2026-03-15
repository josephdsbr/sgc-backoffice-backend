package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.AddressDTO;
import com.neat.sgcbackofficebackend.dto.CompanyByCnpjDTO;
import com.neat.sgcbackofficebackend.dto.CompanyDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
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
        return companyRepository.findByCnpj(cnpj)
                .map(this::toByCnpjDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Company", cnpj));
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
