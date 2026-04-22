package com.neat.sgcbackofficebackend.service;

import com.neat.sgcbackofficebackend.dto.ConfigIndicatorDTO;
import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorAction;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorSetting;
import com.neat.sgcbackofficebackend.repository.ConfigIndicatorSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConfigIndicatorSettingService {

    private final ConfigIndicatorSettingRepository repository;

    public ConfigIndicatorSettingService(ConfigIndicatorSettingRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ConfigIndicatorDTO> findActive() {
        return repository.findByActiveTrueOrderByIndicatorAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public ConfigIndicatorDTO updateValue(ConfigIndicator indicator, ConfigIndicatorAction valueCode) {
        if (!valueCode.isCompatibleWith(indicator.getType())) {
            throw new IllegalArgumentException(
                    "valueCode " + valueCode + " is not valid for indicator " + indicator.name()
                            + " (type " + indicator.getType() + ")");
        }
        ConfigIndicatorSetting setting = repository.findByIndicator(indicator)
                .orElseThrow(() -> new ResourceNotFoundException("ConfigIndicator", indicator.name()));
        setting.setValueCode(valueCode);
        return toDTO(repository.save(setting));
    }

    private ConfigIndicatorDTO toDTO(ConfigIndicatorSetting entity) {
        entity.validateCompatibility();
        return new ConfigIndicatorDTO(
                entity.getId(),
                entity.getIndicator().name(),
                entity.getIndicator().getDescription(),
                entity.getIndicator().getType(),
                String.valueOf(entity.getValueCode().getCode()),
                entity.getActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
