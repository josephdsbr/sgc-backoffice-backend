package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CompanyDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Company;
import com.neat.sgcbackofficebackend.entity.CompanyType;
import com.neat.sgcbackofficebackend.repository.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private com.neat.sgcbackofficebackend.repository.AddressRepository addressRepository;

    private CompanyService companyService;

    @BeforeEach
    void setUp() {
        companyService = new CompanyService(companyRepository, addressRepository);
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(companyRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getByCnpj_notFound_throwsResourceNotFound() {
        when(companyRepository.findByCnpj("12345678000199")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.getByCnpj("12345678000199"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("12345678000199");
    }

    @Test
    void getById_withAddress_mapsAddressDto() {
        UUID id = UUID.randomUUID();
        UUID addrId = UUID.randomUUID();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant updated = Instant.parse("2026-01-02T00:00:00Z");

        Address address = mock(Address.class);
        when(address.getId()).thenReturn(addrId);
        when(address.getPostalCode()).thenReturn("01310-100");
        when(address.getStreet()).thenReturn("Rua A");
        when(address.getNumber()).thenReturn("1");
        when(address.getNeighborhood()).thenReturn("Centro");
        when(address.getCity()).thenReturn("SP");
        when(address.getCountry()).thenReturn("BR");

        Company company = mock(Company.class);
        when(company.getId()).thenReturn(id);
        when(company.getCompanyType()).thenReturn(CompanyType.PROVIDER);
        when(company.getCnpj()).thenReturn("12345678000199");
        when(company.getLegalName()).thenReturn("ACME LTDA");
        when(company.getTradeName()).thenReturn("ACME");
        when(company.getEmail()).thenReturn("a@acme.com");
        when(company.getWebsite()).thenReturn("https://acme.com");
        when(company.getPrimaryPhone()).thenReturn("11999999999");
        when(company.getSecondaryPhone()).thenReturn("11888888888");
        when(company.getActive()).thenReturn(true);
        when(company.getAddress()).thenReturn(address);
        when(company.getCreatedAt()).thenReturn(created);
        when(company.getUpdatedAt()).thenReturn(updated);

        when(companyRepository.findById(id)).thenReturn(Optional.of(company));

        CompanyDTO dto = companyService.getById(id);

        assertThat(dto.address()).isNotNull();
        assertThat(dto.address().street()).isEqualTo("Rua A");
        assertThat(dto.legalName()).isEqualTo("ACME LTDA");
    }

    @Test
    void getById_withoutAddress_addressNullInDto() {
        UUID id = UUID.randomUUID();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant updated = Instant.parse("2026-01-02T00:00:00Z");

        Company company = mock(Company.class);
        when(company.getId()).thenReturn(id);
        when(company.getCompanyType()).thenReturn(CompanyType.OPERATOR);
        when(company.getCnpj()).thenReturn("12345678000199");
        when(company.getLegalName()).thenReturn("Op SA");
        when(company.getTradeName()).thenReturn(null);
        when(company.getEmail()).thenReturn(null);
        when(company.getWebsite()).thenReturn(null);
        when(company.getPrimaryPhone()).thenReturn(null);
        when(company.getSecondaryPhone()).thenReturn(null);
        when(company.getActive()).thenReturn(true);
        when(company.getAddress()).thenReturn(null);
        when(company.getCreatedAt()).thenReturn(created);
        when(company.getUpdatedAt()).thenReturn(updated);

        when(companyRepository.findById(id)).thenReturn(Optional.of(company));

        CompanyDTO dto = companyService.getById(id);

        assertThat(dto.address()).isNull();
    }

    @Test
    void getByCnpj_success_mapsSummaryFields() {
        UUID id = UUID.randomUUID();
        Company company = mock(Company.class);
        when(company.getId()).thenReturn(id);
        when(company.getCompanyType()).thenReturn(CompanyType.PROVIDER);
        when(company.getLegalName()).thenReturn("Credenciada");
        when(company.getActive()).thenReturn(true);

        when(companyRepository.findByCnpj("99887766000155")).thenReturn(Optional.of(company));

        var dto = companyService.getByCnpj("99887766000155");

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.companyType()).isEqualTo(CompanyType.PROVIDER);
        assertThat(dto.legalName()).isEqualTo("Credenciada");
        assertThat(dto.active()).isTrue();
    }
}
