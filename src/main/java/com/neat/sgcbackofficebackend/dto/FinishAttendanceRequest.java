package com.neat.sgcbackofficebackend.dto;

public record FinishAttendanceRequest(
        String observation,
        GeoPayload geo
) {}
