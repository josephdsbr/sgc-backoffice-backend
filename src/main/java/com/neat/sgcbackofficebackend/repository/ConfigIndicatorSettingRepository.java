package com.neat.sgcbackofficebackend.repository;

import com.neat.sgcbackofficebackend.entity.ConfigIndicator;
import com.neat.sgcbackofficebackend.entity.ConfigIndicatorSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConfigIndicatorSettingRepository extends JpaRepository<ConfigIndicatorSetting, UUID> {

    List<ConfigIndicatorSetting> findByActiveTrueOrderByIndicatorAsc();

    Optional<ConfigIndicatorSetting> findByIndicator(ConfigIndicator indicator);
}
