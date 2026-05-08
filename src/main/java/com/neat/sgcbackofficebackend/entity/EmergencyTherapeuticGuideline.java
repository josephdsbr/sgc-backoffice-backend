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
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emergency_therapeutic_guidelines")
@NoArgsConstructor
public class EmergencyTherapeuticGuideline {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private EmergencyAttendance attendance;

    @Column(name = "fluid_type", length = 255)
    private String fluidType;

    @Column(name = "volume", length = 120)
    private String volume;

    @Column(name = "dose", length = 120)
    private String dose;

    @Column(name = "medication", length = 255)
    private String medication;

    @Column(name = "route", length = 60)
    private String route;

    @Column(name = "schedule", length = 60)
    private String schedule;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public EmergencyAttendance getAttendance() { return attendance; }
    public void setAttendance(EmergencyAttendance attendance) { this.attendance = attendance; }
    public String getFluidType() { return fluidType; }
    public void setFluidType(String fluidType) { this.fluidType = fluidType; }
    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }
    public String getDose() { return dose; }
    public void setDose(String dose) { this.dose = dose; }
    public String getMedication() { return medication; }
    public void setMedication(String medication) { this.medication = medication; }
    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
