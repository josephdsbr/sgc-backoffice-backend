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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendances")
@NoArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private AttendanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_type", nullable = false, length = 20)
    private AttendanceType attendanceType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false)
    private Beneficiary beneficiary;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professional_id", nullable = false)
    private Professional professional;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "injunction_id")
    private Injunction injunction;

    @Column(name = "location_description", columnDefinition = "TEXT")
    private String locationDescription;

    @Column(name = "observation", columnDefinition = "TEXT")
    private String observation;

    @Column(name = "has_companion", nullable = false)
    private boolean hasCompanion = true;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by")
    private User requestedBy;

    @Column(name = "start_approved_at")
    private Instant startApprovedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_approved_by")
    private User startApprovedBy;

    @Column(name = "start_glossed_at")
    private Instant startGlossedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_glossed_by")
    private User startGlossedBy;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "operator_final_decision_at")
    private Instant operatorFinalDecisionAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_final_decision_by")
    private User operatorFinalDecisionBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "operator_final_decision", length = 20)
    private OperatorFinalDecision operatorFinalDecision;

    @Column(name = "operator_final_notes", columnDefinition = "TEXT")
    private String operatorFinalNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (requestedAt == null) {
            requestedAt = now;
        }
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }
    public AttendanceType getAttendanceType() { return attendanceType; }
    public void setAttendanceType(AttendanceType attendanceType) { this.attendanceType = attendanceType; }
    public Beneficiary getBeneficiary() { return beneficiary; }
    public void setBeneficiary(Beneficiary beneficiary) { this.beneficiary = beneficiary; }
    public Professional getProfessional() { return professional; }
    public void setProfessional(Professional professional) { this.professional = professional; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public Injunction getInjunction() { return injunction; }
    public void setInjunction(Injunction injunction) { this.injunction = injunction; }
    public String getLocationDescription() { return locationDescription; }
    public void setLocationDescription(String locationDescription) { this.locationDescription = locationDescription; }
    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }
    public boolean isHasCompanion() { return hasCompanion; }
    public void setHasCompanion(boolean hasCompanion) { this.hasCompanion = hasCompanion; }
    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }
    public User getRequestedBy() { return requestedBy; }
    public void setRequestedBy(User requestedBy) { this.requestedBy = requestedBy; }
    public Instant getStartApprovedAt() { return startApprovedAt; }
    public void setStartApprovedAt(Instant startApprovedAt) { this.startApprovedAt = startApprovedAt; }
    public User getStartApprovedBy() { return startApprovedBy; }
    public void setStartApprovedBy(User startApprovedBy) { this.startApprovedBy = startApprovedBy; }
    public Instant getStartGlossedAt() { return startGlossedAt; }
    public void setStartGlossedAt(Instant startGlossedAt) { this.startGlossedAt = startGlossedAt; }
    public User getStartGlossedBy() { return startGlossedBy; }
    public void setStartGlossedBy(User startGlossedBy) { this.startGlossedBy = startGlossedBy; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public Instant getOperatorFinalDecisionAt() { return operatorFinalDecisionAt; }
    public void setOperatorFinalDecisionAt(Instant operatorFinalDecisionAt) { this.operatorFinalDecisionAt = operatorFinalDecisionAt; }
    public User getOperatorFinalDecisionBy() { return operatorFinalDecisionBy; }
    public void setOperatorFinalDecisionBy(User operatorFinalDecisionBy) { this.operatorFinalDecisionBy = operatorFinalDecisionBy; }
    public OperatorFinalDecision getOperatorFinalDecision() { return operatorFinalDecision; }
    public void setOperatorFinalDecision(OperatorFinalDecision operatorFinalDecision) { this.operatorFinalDecision = operatorFinalDecision; }
    public String getOperatorFinalNotes() { return operatorFinalNotes; }
    public void setOperatorFinalNotes(String operatorFinalNotes) { this.operatorFinalNotes = operatorFinalNotes; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
