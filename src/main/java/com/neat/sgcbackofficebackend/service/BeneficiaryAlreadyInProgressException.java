package com.neat.sgcbackofficebackend.service;

import java.util.UUID;

public class BeneficiaryAlreadyInProgressException extends AttendanceConflictException {

    public BeneficiaryAlreadyInProgressException(String message) {
        this(message, null);
    }

    public BeneficiaryAlreadyInProgressException(String message, UUID validationEventId) {
        super(message, validationEventId);
    }
}
