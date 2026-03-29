package com.neat.sgcbackofficebackend.service;

public class ProfessionalAlreadyInProgressException extends RuntimeException {

    public ProfessionalAlreadyInProgressException(String message) {
        super(message);
    }
}
