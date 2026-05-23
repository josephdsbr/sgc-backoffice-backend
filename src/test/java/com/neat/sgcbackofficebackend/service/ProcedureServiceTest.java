package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.CreateProcedureRequest;
import com.neat.sgcbackofficebackend.dto.ProcedureDTO;
import com.neat.sgcbackofficebackend.dto.UpdateProcedureRequest;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.ProcedureType;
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

        procedureService.findAll(pageable, "101", "consulta", null, ProcedureType.EXAM);

        verify(procedureRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void create_success() {
        when(procedureRepository.existsByCode("NEW")).thenReturn(false);
        when(procedureRepository.save(any(Procedure.class))).thenAnswer(inv -> {
            Procedure p = inv.getArgument(0);
            p.setId(UUID.randomUUID());
            p.setCreatedAt(Instant.now());
            p.setUpdatedAt(Instant.now());
            return p;
        });

        ProcedureDTO dto = procedureService.create(
                new CreateProcedureRequest("NEW", ProcedureType.EXAM, "Raio-X", "desc", 30, new BigDecimal("10")));

        assertThat(dto.code()).isEqualTo("NEW");
        assertThat(dto.type()).isEqualTo(ProcedureType.EXAM);
    }

    @Test
    void create_duplicateCode_throws() {
        when(procedureRepository.existsByCode("X")).thenReturn(true);
        assertThatThrownBy(() -> procedureService.create(
                new CreateProcedureRequest("X", ProcedureType.PROCEDURE, "N", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(procedureRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> procedureService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_duplicateCode_throwsIllegalArgument() {
        UUID id = UUID.randomUUID();
        Procedure procedure = new Procedure();
        procedure.setId(id);
        when(procedureRepository.findById(id)).thenReturn(Optional.of(procedure));
        when(procedureRepository.existsByCodeAndIdNot("X", id)).thenReturn(true);

        assertThatThrownBy(() -> procedureService.update(id,
                new UpdateProcedureRequest("X", ProcedureType.PROCEDURE, "N", null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_success_persistsType() {
        UUID id = UUID.randomUUID();
        Procedure procedure = new Procedure();
        procedure.setId(id);
        procedure.setCode("OLD");
        procedure.setType(ProcedureType.PROCEDURE);
        procedure.setName("Old");
        procedure.setCreatedAt(Instant.now());
        procedure.setUpdatedAt(Instant.now());

        when(procedureRepository.findById(id)).thenReturn(Optional.of(procedure));
        when(procedureRepository.existsByCodeAndIdNot("NEW", id)).thenReturn(false);
        when(procedureRepository.save(any(Procedure.class))).thenAnswer(inv -> inv.getArgument(0));

        ProcedureDTO dto = procedureService.update(id,
                new UpdateProcedureRequest("NEW", ProcedureType.EXAM, "New name", null, 45, new BigDecimal("99.50")));

        assertThat(dto.type()).isEqualTo(ProcedureType.EXAM);
        assertThat(dto.code()).isEqualTo("NEW");
    }
}
