package com.neat.sgcbackofficebackend.dto;

public record StartAttendanceRequest(
        String locationDescription,
        String observation,
        GeoPayload geo
) {}
