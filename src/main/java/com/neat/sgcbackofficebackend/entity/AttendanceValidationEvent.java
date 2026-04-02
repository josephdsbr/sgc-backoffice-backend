package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_validation_events")
@NoArgsConstructor
public class AttendanceValidationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private Attendance attendance;

    @Enumerated(EnumType.STRING)
    @Column(name = "phase", nullable = false, length = 20)
    private ValidationPhase phase;

    @Enumerated(EnumType.STRING)
    @Column(name = "indicator", nullable = false, length = 120)
    private ConfigIndicator indicator;

    @Column(name = "outcome", nullable = false, length = 1)
    private ConfigIndicatorAction outcome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "related_attendance_id")
    private Attendance relatedAttendance;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @PrePersist
    void prePersist() {
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Attendance getAttendance() {
        return attendance;
    }

    public void setAttendance(Attendance attendance) {
        this.attendance = attendance;
    }

    public ValidationPhase getPhase() {
        return phase;
    }

    public void setPhase(ValidationPhase phase) {
        this.phase = phase;
    }

    public ConfigIndicator getIndicator() {
        return indicator;
    }

    public void setIndicator(ConfigIndicator indicator) {
        this.indicator = indicator;
    }

    public ConfigIndicatorAction getOutcome() {
        return outcome;
    }

    public void setOutcome(ConfigIndicatorAction outcome) {
        this.outcome = outcome;
    }

    public Attendance getRelatedAttendance() {
        return relatedAttendance;
    }

    public void setRelatedAttendance(Attendance relatedAttendance) {
        this.relatedAttendance = relatedAttendance;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }
}
