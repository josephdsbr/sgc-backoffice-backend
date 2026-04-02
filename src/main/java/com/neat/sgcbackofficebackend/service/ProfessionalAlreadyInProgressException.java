package com.neat.sgcbackofficebackend.service;

import java.util.UUID;

public class ProfessionalAlreadyInProgressException extends AttendanceConflictException {

    public ProfessionalAlreadyInProgressException(String message) {
        this(message, null);
    }

    public ProfessionalAlreadyInProgressException(String message, UUID validationEventId) {
        super(message, validationEventId);
    }
}
