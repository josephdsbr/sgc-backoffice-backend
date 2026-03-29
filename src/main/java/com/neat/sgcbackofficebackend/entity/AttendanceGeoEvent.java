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
@Table(name = "attendance_geo_events")
@NoArgsConstructor
public class AttendanceGeoEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private Attendance attendance;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private GeoEventType eventType;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "device_latitude")
    private Double deviceLatitude;

    @Column(name = "device_longitude")
    private Double deviceLongitude;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "ip_country", length = 100)
    private String ipCountry;

    @Column(name = "ip_region", length = 100)
    private String ipRegion;

    @Column(name = "ip_city", length = 100)
    private String ipCity;

    @Column(name = "ip_latitude")
    private Double ipLatitude;

    @Column(name = "ip_longitude")
    private Double ipLongitude;

    @Column(name = "isp", length = 255)
    private String isp;

    @Column(name = "ip_organization", length = 255)
    private String ipOrganization;

    @Column(name = "vpn")
    private Boolean vpn;

    @Column(name = "connection_type", length = 50)
    private String connectionType;

    @Column(name = "raw_payload", columnDefinition = "TEXT")
    private String rawPayload;

    @PrePersist
    void prePersist() {
        if (capturedAt == null) {
            capturedAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Attendance getAttendance() { return attendance; }
    public void setAttendance(Attendance attendance) { this.attendance = attendance; }
    public GeoEventType getEventType() { return eventType; }
    public void setEventType(GeoEventType eventType) { this.eventType = eventType; }
    public Instant getCapturedAt() { return capturedAt; }
    public void setCapturedAt(Instant capturedAt) { this.capturedAt = capturedAt; }
    public Double getDeviceLatitude() { return deviceLatitude; }
    public void setDeviceLatitude(Double deviceLatitude) { this.deviceLatitude = deviceLatitude; }
    public Double getDeviceLongitude() { return deviceLongitude; }
    public void setDeviceLongitude(Double deviceLongitude) { this.deviceLongitude = deviceLongitude; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getIpCountry() { return ipCountry; }
    public void setIpCountry(String ipCountry) { this.ipCountry = ipCountry; }
    public String getIpRegion() { return ipRegion; }
    public void setIpRegion(String ipRegion) { this.ipRegion = ipRegion; }
    public String getIpCity() { return ipCity; }
    public void setIpCity(String ipCity) { this.ipCity = ipCity; }
    public Double getIpLatitude() { return ipLatitude; }
    public void setIpLatitude(Double ipLatitude) { this.ipLatitude = ipLatitude; }
    public Double getIpLongitude() { return ipLongitude; }
    public void setIpLongitude(Double ipLongitude) { this.ipLongitude = ipLongitude; }
    public String getIsp() { return isp; }
    public void setIsp(String isp) { this.isp = isp; }
    public String getIpOrganization() { return ipOrganization; }
    public void setIpOrganization(String ipOrganization) { this.ipOrganization = ipOrganization; }
    public Boolean getVpn() { return vpn; }
    public void setVpn(Boolean vpn) { this.vpn = vpn; }
    public String getConnectionType() { return connectionType; }
    public void setConnectionType(String connectionType) { this.connectionType = connectionType; }
    public String getRawPayload() { return rawPayload; }
    public void setRawPayload(String rawPayload) { this.rawPayload = rawPayload; }
}
