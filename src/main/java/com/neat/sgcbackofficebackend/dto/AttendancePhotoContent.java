package com.neat.sgcbackofficebackend.dto;

/**
 * Corpo binário da foto e tipo MIME para resposta HTTP.
 */
public record AttendancePhotoContent(byte[] data, String contentType) {}
