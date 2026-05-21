package com.neat.sgcbackofficebackend.service;

/**
 * Regra de negócio RBAC violada (códigos de permissão ou grupos inválidos) — HTTP 422.
 */
public class RbacValidationException extends RuntimeException {

    public RbacValidationException(String message) {
        super(message);
    }
}
