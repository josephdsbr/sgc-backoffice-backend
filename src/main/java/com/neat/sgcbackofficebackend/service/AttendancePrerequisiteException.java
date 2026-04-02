package com.neat.sgcbackofficebackend.service;

/**
 * Pré-requisitos para iniciar atendimento não atendidos (fotos obrigatórias, localização, etc.).
 */
public class AttendancePrerequisiteException extends RuntimeException {

    public AttendancePrerequisiteException(String message) {
        super(message);
    }
}
