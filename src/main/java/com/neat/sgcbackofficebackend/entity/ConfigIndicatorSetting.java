package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "config_indicators")
@NoArgsConstructor
@AllArgsConstructor
public class ConfigIndicatorSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "indicator", nullable = false, unique = true, length = 120)
    private ConfigIndicator indicator;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "value_code", nullable = false, length = 1)
    private ConfigIndicatorAction valueCode;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        validateCompatibility();
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        validateCompatibility();
        this.updatedAt = Instant.now();
    }

    public void validateCompatibility() {
        if (indicator == null || valueCode == null) {
            return;
        }
        if (!valueCode.isCompatibleWith(indicator.getType())) {
            throw new IllegalStateException(
                    "Invalid value_code '" + valueCode.getCode() + "' for indicator '" + indicator.name() + "'"
            );
        }
    }

    public UUID getId() { return id; }
    public ConfigIndicator getIndicator() { return indicator; }
    public ConfigIndicatorAction getValueCode() { return valueCode; }

    public void setValueCode(ConfigIndicatorAction valueCode) {
        this.valueCode = valueCode;
    }

    public Boolean getActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
