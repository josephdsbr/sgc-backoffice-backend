package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.dto.UpdateProcedureRequest;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.repository.ProcedureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcedureServiceTest {

    @Mock
    private ProcedureRepository procedureRepository;

    private ProcedureService procedureService;

    @BeforeEach
    void setUp() {
        procedureService = new ProcedureService(procedureRepository);
    }

    @Test
    void findAll_usesSpecificationAndPageable() {
        Pageable pageable = PageRequest.of(0, 10);
        when(procedureRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of()));

        procedureService.findAll(pageable, "101", "consulta", null);

        verify(procedureRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(procedureRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> procedureService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getById_success_mapsDto() {
        UUID id = UUID.randomUUID();
        Instant created = Instant.parse("2026-03-01T10:00:00Z");
        Instant updated = Instant.parse("2026-03-02T10:00:00Z");

        Procedure procedure = mock(Procedure.class);
        when(procedure.getId()).thenReturn(id);
        when(procedure.getCode()).thenReturn("P-01");
        when(procedure.getName()).thenReturn("Sessão");
        when(procedure.getDescription()).thenReturn("Desc");
        when(procedure.getExpectedApplicationMinutes()).thenReturn(50);
        when(procedure.getValue()).thenReturn(new BigDecimal("123.45"));
        when(procedure.getCreatedAt()).thenReturn(created);
        when(procedure.getUpdatedAt()).thenReturn(updated);

        when(procedureRepository.findById(id)).thenReturn(Optional.of(procedure));

        ProcedureDTO dto = procedureService.getById(id);

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.code()).isEqualTo("P-01");
        assertThat(dto.name()).isEqualTo("Sessão");
        assertThat(dto.expectedApplicationMinutes()).isEqualTo(50);
        assertThat(dto.value()).isEqualByComparingTo(new BigDecimal("123.45"));
        assertThat(dto.createdAt()).isEqualTo(created);
    }

    @Test
    void update_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(procedureRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> procedureService.update(id, new UpdateProcedureRequest("C", "N", null, null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_duplicateCode_throwsIllegalArgument() {
        UUID id = UUID.randomUUID();
        Procedure procedure = new Procedure();
        procedure.setId(id);
        when(procedureRepository.findById(id)).thenReturn(Optional.of(procedure));
        when(procedureRepository.existsByCodeAndIdNot("X", id)).thenReturn(true);

        assertThatThrownBy(() -> procedureService.update(id, new UpdateProcedureRequest("X", "N", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already in use");
    }

    @Test
    void update_success_persists() {
        UUID id = UUID.randomUUID();
        Instant created = Instant.parse("2026-03-01T10:00:00Z");
        Procedure procedure = new Procedure();
        procedure.setId(id);
        procedure.setCode("OLD");
        procedure.setName("Old name");
        procedure.setDescription("d");
        procedure.setExpectedApplicationMinutes(10);
        procedure.setValue(new BigDecimal("1.00"));
        procedure.setCreatedAt(created);
        procedure.setUpdatedAt(created);

        when(procedureRepository.findById(id)).thenReturn(Optional.of(procedure));
        when(procedureRepository.existsByCodeAndIdNot("NEW", id)).thenReturn(false);
        when(procedureRepository.save(any(Procedure.class))).thenAnswer(inv -> inv.getArgument(0));

        ProcedureDTO dto = procedureService.update(
                id,
                new UpdateProcedureRequest("NEW", "New name", "  ", 45, new BigDecimal("99.50"))
        );

        assertThat(dto.code()).isEqualTo("NEW");
        assertThat(dto.name()).isEqualTo("New name");
        assertThat(dto.description()).isNull();
        assertThat(dto.expectedApplicationMinutes()).isEqualTo(45);
        assertThat(dto.value()).isEqualByComparingTo(new BigDecimal("99.50"));
        verify(procedureRepository).save(procedure);
    }
}
