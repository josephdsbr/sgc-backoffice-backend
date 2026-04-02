package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.InjunctionSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Address;
import com.neat.sgcbackofficebackend.entity.Beneficiary;
import com.neat.sgcbackofficebackend.entity.Injunction;
import com.neat.sgcbackofficebackend.entity.Plan;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.Professional;
import com.neat.sgcbackofficebackend.repository.BeneficiaryRepository;
import com.neat.sgcbackofficebackend.repository.InjunctionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeneficiaryServiceTest {

    @Mock
    private BeneficiaryRepository beneficiaryRepository;

    @Mock
    private InjunctionRepository injunctionRepository;

    private BeneficiaryService beneficiaryService;

    @BeforeEach
    void setUp() {
        beneficiaryService = new BeneficiaryService(beneficiaryRepository, injunctionRepository);
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(beneficiaryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> beneficiaryService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getByCardNumber_noInjunctions_returnsEmptyList() {
        UUID beneficiaryId = UUID.randomUUID();
        Beneficiary beneficiary = mockBeneficiaryForDto(beneficiaryId, "CARD-001");
        when(beneficiaryRepository.findFirstByCardNumber("CARD-001")).thenReturn(Optional.of(beneficiary));
        when(injunctionRepository.findByBeneficiary_Id(beneficiaryId)).thenReturn(List.of());

        var result = beneficiaryService.getByCardNumber("CARD-001");

        assertThat(result.injunctions()).isEmpty();
        assertThat(result.beneficiary().cardNumber()).isEqualTo("CARD-001");
    }

    @Test
    void getByCardNumber_withInjunction_mapsSummary() {
        UUID beneficiaryId = UUID.randomUUID();
        Beneficiary beneficiary = mockBeneficiaryForDto(beneficiaryId, "CARD-002");

        UUID injId = UUID.randomUUID();
        UUID procId = UUID.randomUUID();
        Instant created = Instant.parse("2026-03-01T10:00:00Z");
        Instant updated = Instant.parse("2026-03-02T10:00:00Z");

        Professional professional = mock(Professional.class);
        UUID professionalId = UUID.randomUUID();
        when(professional.getId()).thenReturn(professionalId);
        when(professional.getName()).thenReturn("Dr. Silva");

        Procedure procedure = mock(Procedure.class);
        when(procedure.getId()).thenReturn(procId);
        when(procedure.getCode()).thenReturn("PROC-1");
        when(procedure.getName()).thenReturn("Procedimento X");

        Injunction injunction = mock(Injunction.class);
        when(injunction.getId()).thenReturn(injId);
        when(injunction.getInjunctionNumber()).thenReturn("LIM-99");
        when(injunction.getEmissionDate()).thenReturn(LocalDate.of(2026, 2, 1));
        when(injunction.getActive()).thenReturn(true);
        when(injunction.getProfessional()).thenReturn(professional);
        when(injunction.getProcedure()).thenReturn(procedure);
        when(injunction.getInjunctionText()).thenReturn("texto");
        when(injunction.getSessionQuantity()).thenReturn(10);
        when(injunction.getFrequencyDetermined()).thenReturn("weekly");
        when(injunction.getCreatedAt()).thenReturn(created);
        when(injunction.getUpdatedAt()).thenReturn(updated);

        when(beneficiaryRepository.findFirstByCardNumber("CARD-002")).thenReturn(Optional.of(beneficiary));
        when(injunctionRepository.findByBeneficiary_Id(beneficiaryId)).thenReturn(List.of(injunction));

        var result = beneficiaryService.getByCardNumber("CARD-002");

        assertThat(result.injunctions()).hasSize(1);
        InjunctionSummaryDTO summary = result.injunctions().getFirst();
        assertThat(summary.id()).isEqualTo(injId);
        assertThat(summary.professionalId()).isEqualTo(professionalId);
        assertThat(summary.professionalName()).isEqualTo("Dr. Silva");
        assertThat(summary.procedureId()).isEqualTo(procId);
        assertThat(summary.procedureCode()).isEqualTo("PROC-1");
        assertThat(summary.procedureName()).isEqualTo("Procedimento X");
        assertThat(summary.sessionQuantity()).isEqualTo(10);
    }

    private static Beneficiary mockBeneficiaryForDto(UUID beneficiaryId, String cardNumber) {
        UUID planId = UUID.randomUUID();
        UUID addressId = UUID.randomUUID();
        Instant created = Instant.parse("2025-06-01T08:00:00Z");
        Instant updated = Instant.parse("2025-06-02T08:00:00Z");

        Plan plan = mock(Plan.class);
        when(plan.getId()).thenReturn(planId);
        when(plan.getName()).thenReturn("Plano Ouro");

        Address address = mock(Address.class);
        when(address.getId()).thenReturn(addressId);
        when(address.getPostalCode()).thenReturn("01310-100");
        when(address.getStreet()).thenReturn("Av. Paulista");
        when(address.getNumber()).thenReturn("1000");
        when(address.getNeighborhood()).thenReturn("Bela Vista");
        when(address.getCity()).thenReturn("São Paulo");
        when(address.getCountry()).thenReturn("BR");

        Beneficiary beneficiary = mock(Beneficiary.class);
        when(beneficiary.getId()).thenReturn(beneficiaryId);
        when(beneficiary.getPlan()).thenReturn(plan);
        when(beneficiary.getActive()).thenReturn(true);
        when(beneficiary.getCardNumber()).thenReturn(cardNumber);
        when(beneficiary.getCardValidityDate()).thenReturn(LocalDate.of(2027, 12, 31));
        when(beneficiary.getAddress()).thenReturn(address);
        when(beneficiary.getHomePhone()).thenReturn("11-1111");
        when(beneficiary.getMobilePhone()).thenReturn("11-99999");
        when(beneficiary.getRg()).thenReturn("12.345.678");
        when(beneficiary.getCpf()).thenReturn("12345678901");
        when(beneficiary.getEmail()).thenReturn("b@mail.com");
        when(beneficiary.getBirthDate()).thenReturn(LocalDate.of(1990, 1, 1));
        when(beneficiary.getResponsibleName()).thenReturn("Resp");
        when(beneficiary.getResponsibleCpf()).thenReturn("10987654321");
        when(beneficiary.getResponsibleRg()).thenReturn("98.765.432");
        when(beneficiary.getCreatedAt()).thenReturn(created);
        when(beneficiary.getUpdatedAt()).thenReturn(updated);

        return beneficiary;
    }
}
