package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.PlanDTO;
import com.neat.sgcbackofficebackend.dto.ProcedureSummaryDTO;
import com.neat.sgcbackofficebackend.entity.Plan;
import com.neat.sgcbackofficebackend.entity.Procedure;
import com.neat.sgcbackofficebackend.entity.ProcedureType;
import com.neat.sgcbackofficebackend.repository.PlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock
    private PlanRepository planRepository;

    private PlanService planService;

    @BeforeEach
    void setUp() {
        planService = new PlanService(planRepository);
    }

    @Test
    void getById_notFound_throwsResourceNotFound() {
        UUID id = UUID.randomUUID();
        when(planRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> planService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getById_emptyProcedures_returnsEmptyList() {
        UUID id = UUID.randomUUID();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant updated = Instant.parse("2026-01-02T00:00:00Z");

        Plan plan = mock(Plan.class);
        when(plan.getId()).thenReturn(id);
        when(plan.getName()).thenReturn("Plano Básico");
        when(plan.getActive()).thenReturn(true);
        when(plan.getProcedures()).thenReturn(List.of());
        when(plan.getCreatedAt()).thenReturn(created);
        when(plan.getUpdatedAt()).thenReturn(updated);

        when(planRepository.findById(id)).thenReturn(Optional.of(plan));

        PlanDTO dto = planService.getById(id);

        assertThat(dto.procedures()).isEmpty();
        assertThat(dto.name()).isEqualTo("Plano Básico");
    }

    @Test
    void getById_withProcedures_mapsProcedureSummaries() {
        UUID planId = UUID.randomUUID();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        Instant created = Instant.parse("2026-01-01T00:00:00Z");
        Instant updated = Instant.parse("2026-01-02T00:00:00Z");

        Procedure proc1 = mock(Procedure.class);
        when(proc1.getId()).thenReturn(p1);
        when(proc1.getCode()).thenReturn("C1");
        when(proc1.getType()).thenReturn(ProcedureType.PROCEDURE);
        when(proc1.getName()).thenReturn("Nome A");

        Procedure proc2 = mock(Procedure.class);
        when(proc2.getId()).thenReturn(p2);
        when(proc2.getCode()).thenReturn("C2");
        when(proc2.getType()).thenReturn(ProcedureType.PROCEDURE);
        when(proc2.getName()).thenReturn("Nome B");

        Plan plan = mock(Plan.class);
        when(plan.getId()).thenReturn(planId);
        when(plan.getName()).thenReturn("Plano Full");
        when(plan.getActive()).thenReturn(true);
        when(plan.getProcedures()).thenReturn(List.of(proc1, proc2));
        when(plan.getCreatedAt()).thenReturn(created);
        when(plan.getUpdatedAt()).thenReturn(updated);

        when(planRepository.findById(planId)).thenReturn(Optional.of(plan));

        PlanDTO dto = planService.getById(planId);

        assertThat(dto.procedures()).hasSize(2);
        assertThat(dto.procedures()).containsExactly(
                new ProcedureSummaryDTO(p1, "C1", com.neat.sgcbackofficebackend.entity.ProcedureType.PROCEDURE, "Nome A"),
                new ProcedureSummaryDTO(p2, "C2", com.neat.sgcbackofficebackend.entity.ProcedureType.PROCEDURE, "Nome B")
        );
    }
}
