package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.repository.ProcedureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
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
}
