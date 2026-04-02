package com.neat.sgcbackofficebackend.service;

import java.util.UUID;

/**
 * Conflito de atendimento concorrente; pode incluir o id do {@code AttendanceValidationEvent} persistido.
 */
public abstract class AttendanceConflictException extends RuntimeException {

    private final UUID validationEventId;

    protected AttendanceConflictException(String message, UUID validationEventId) {
        super(message);
        this.validationEventId = validationEventId;
    }

    public UUID getValidationEventId() {
        return validationEventId;
    }
}
