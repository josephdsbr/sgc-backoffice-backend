package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.GeoEventType;

import java.time.Instant;
import java.util.UUID;

public record AttendanceGeoEventDTO(
        UUID id,
        GeoEventType eventType,
        Instant capturedAt,
        Double deviceLatitude,
        Double deviceLongitude,
        String ipAddress,
        String ipCountry,
        String ipRegion,
        String ipCity,
        Double ipLatitude,
        Double ipLongitude,
        String isp,
        String ipOrganization,
        Boolean vpn,
        String connectionType
) {}
