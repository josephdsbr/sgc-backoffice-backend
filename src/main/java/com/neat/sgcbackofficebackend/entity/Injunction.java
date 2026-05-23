package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "injunctions")
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Injunction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "injunction_number", nullable = false, length = 100)
    private String injunctionNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "beneficiary_id", nullable = false)
    private Beneficiary beneficiary;

    @Column(name = "emission_date")
    private LocalDate emissionDate;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professional_id", nullable = false)
    private Professional professional;

    @Column(name = "injunction_text", columnDefinition = "TEXT")
    private String injunctionText;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "procedure_id", nullable = false)
    private Procedure procedure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private District district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "court_id")
    private Court court;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "judge_id")
    private Judge judge;

    @Column(name = "session_quantity")
    private Integer sessionQuantity;

    @Column(name = "frequency_determined", length = 100)
    private String frequencyDetermined;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getInjunctionNumber() { return injunctionNumber; }
    public Beneficiary getBeneficiary() { return beneficiary; }
    public LocalDate getEmissionDate() { return emissionDate; }
    public Boolean getActive() { return active; }
    public Professional getProfessional() { return professional; }
    public String getInjunctionText() { return injunctionText; }
    public Procedure getProcedure() { return procedure; }
    public void setProcedure(Procedure procedure) { this.procedure = procedure; }
    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }
    public Court getCourt() { return court; }
    public void setCourt(Court court) { this.court = court; }
    public Judge getJudge() { return judge; }
    public void setJudge(Judge judge) { this.judge = judge; }
    public void setInjunctionNumber(String injunctionNumber) { this.injunctionNumber = injunctionNumber; }
    public void setBeneficiary(Beneficiary beneficiary) { this.beneficiary = beneficiary; }
    public void setEmissionDate(LocalDate emissionDate) { this.emissionDate = emissionDate; }
    public void setActive(Boolean active) { this.active = active; }
    public void setProfessional(Professional professional) { this.professional = professional; }
    public void setInjunctionText(String injunctionText) { this.injunctionText = injunctionText; }
    public Integer getSessionQuantity() { return sessionQuantity; }
    public void setSessionQuantity(Integer sessionQuantity) { this.sessionQuantity = sessionQuantity; }
    public void setFrequencyDetermined(String frequencyDetermined) { this.frequencyDetermined = frequencyDetermined; }
    public String getFrequencyDetermined() { return frequencyDetermined; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
