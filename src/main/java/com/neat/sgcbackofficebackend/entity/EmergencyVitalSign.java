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
@Table(name = "emergency_vital_signs")
@NoArgsConstructor
public class EmergencyVitalSign {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private EmergencyAttendance attendance;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    @Column(name = "moment_label", length = 20)
    private String momentLabel;

    @Column(name = "blood_pressure", length = 20)
    private String bloodPressure;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "respiratory_rate")
    private Integer respiratoryRate;

    @Column(name = "oxygen_saturation")
    private Double oxygenSaturation;

    @Column(name = "axillary_temperature")
    private Double axillaryTemperature;

    @Column(name = "glycemia")
    private Integer glycemia;

    @Column(name = "apgar")
    private Integer apgar;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (measuredAt == null) {
            measuredAt = now;
        }
        createdAt = now;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public EmergencyAttendance getAttendance() { return attendance; }
    public void setAttendance(EmergencyAttendance attendance) { this.attendance = attendance; }
    public Instant getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(Instant measuredAt) { this.measuredAt = measuredAt; }
    public String getMomentLabel() { return momentLabel; }
    public void setMomentLabel(String momentLabel) { this.momentLabel = momentLabel; }
    public String getBloodPressure() { return bloodPressure; }
    public void setBloodPressure(String bloodPressure) { this.bloodPressure = bloodPressure; }
    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }
    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer respiratoryRate) { this.respiratoryRate = respiratoryRate; }
    public Double getOxygenSaturation() { return oxygenSaturation; }
    public void setOxygenSaturation(Double oxygenSaturation) { this.oxygenSaturation = oxygenSaturation; }
    public Double getAxillaryTemperature() { return axillaryTemperature; }
    public void setAxillaryTemperature(Double axillaryTemperature) { this.axillaryTemperature = axillaryTemperature; }
    public Integer getGlycemia() { return glycemia; }
    public void setGlycemia(Integer glycemia) { this.glycemia = glycemia; }
    public Integer getApgar() { return apgar; }
    public void setApgar(Integer apgar) { this.apgar = apgar; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
