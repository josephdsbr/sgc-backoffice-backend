package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ConfigIndicatorDTO;
import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorSetting;
import com.neat.sgcbackofficebackend.repository.ConfigIndicatorSettingRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigIndicatorSettingServiceTest {

    @Mock
    private ConfigIndicatorSettingRepository repository;

    private ConfigIndicatorSettingService service;

    @BeforeEach
    void setUp() {
        service = new ConfigIndicatorSettingService(repository);
    }

    @Test
    void findActive_returnsEmptyWhenRepositoryReturnsNothing() {
        when(repository.findByActiveTrueOrderByIndicatorAsc()).thenReturn(List.of());

        assertThat(service.findActive()).isEmpty();
    }

    @Test
    void findActive_mapsEntitiesToDtos() {
        Instant now = Instant.parse("2025-01-01T12:00:00Z");
        UUID id = UUID.randomUUID();
        ConfigIndicatorSetting entity = mock(ConfigIndicatorSetting.class);
        when(entity.getId()).thenReturn(id);
        when(entity.getIndicator()).thenReturn(ConfigIndicator.METADATA_INTEGRATION);
        when(entity.getValueCode()).thenReturn(ConfigIndicatorAction.YES);
        when(entity.getActive()).thenReturn(true);
        when(entity.getCreatedAt()).thenReturn(now);
        when(entity.getUpdatedAt()).thenReturn(now);
        when(repository.findByActiveTrueOrderByIndicatorAsc()).thenReturn(List.of(entity));

        List<ConfigIndicatorDTO> result = service.findActive();

        assertThat(result).hasSize(1);
        ConfigIndicatorDTO dto = result.getFirst();
        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.indicator()).isEqualTo("METADATA_INTEGRATION");
        assertThat(dto.valueCode()).isEqualTo("S");
        assertThat(dto.active()).isTrue();
    }

    @Test
    void updateValue_incompatibleValue_throwsIllegalArgument() {
        assertThatThrownBy(() -> service.updateValue(ConfigIndicator.METADATA_INTEGRATION, ConfigIndicatorAction.BLOCK))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateValue_notFound_throwsResourceNotFound() {
        when(repository.findByIndicator(ConfigIndicator.METADATA_INTEGRATION)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateValue(ConfigIndicator.METADATA_INTEGRATION, ConfigIndicatorAction.NO))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateValue_persistsAndReturnsDto() {
        Instant created = Instant.parse("2025-01-01T12:00:00Z");
        UUID id = UUID.randomUUID();
        ConfigIndicatorSetting entity = mock(ConfigIndicatorSetting.class);
        when(entity.getId()).thenReturn(id);
        when(entity.getIndicator()).thenReturn(ConfigIndicator.METADATA_INTEGRATION);
        when(entity.getValueCode()).thenReturn(ConfigIndicatorAction.NO);
        when(entity.getActive()).thenReturn(true);
        when(entity.getCreatedAt()).thenReturn(created);
        when(entity.getUpdatedAt()).thenReturn(created);

        when(repository.findByIndicator(ConfigIndicator.METADATA_INTEGRATION)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);

        ConfigIndicatorDTO dto = service.updateValue(ConfigIndicator.METADATA_INTEGRATION, ConfigIndicatorAction.NO);

        assertThat(dto.valueCode()).isEqualTo("N");
        verify(entity).setValueCode(ConfigIndicatorAction.NO);
        verify(repository).save(entity);
    }
}
