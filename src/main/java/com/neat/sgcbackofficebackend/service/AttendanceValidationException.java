package com.neat.sgcbackofficebackend.service;

/**
 * Regra de negócio violada na criação ou alteração de atendimento (HTTP 422).
 */
public class AttendanceValidationException extends RuntimeException {

    public AttendanceValidationException(String message) {
        super(message);
    }
}
