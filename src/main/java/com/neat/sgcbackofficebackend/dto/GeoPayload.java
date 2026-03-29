package com.neat.sgcbackofficebackend.dto;

/**
 * Dados de geolocalização enviados pelo cliente (dispositivo).
 */
public record GeoPayload(
        Double deviceLatitude,
        Double deviceLongitude
) {}
