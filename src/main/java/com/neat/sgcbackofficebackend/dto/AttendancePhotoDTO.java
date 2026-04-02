package com.neat.sgcbackofficebackend.dto;

import com.neat.sgcbackofficebackend.entity.PhotoMoment;
import com.neat.sgcbackofficebackend.entity.PhotoSubject;

import java.time.Instant;
import java.util.UUID;

public record AttendancePhotoDTO(
        UUID id,
        PhotoSubject subject,
        PhotoMoment moment,
        Instant capturedAt,
        Double latitude,
        Double longitude,
        String ipAddress,
        String contentType,
        String fileName,
        Long fileSizeBytes
) {}
