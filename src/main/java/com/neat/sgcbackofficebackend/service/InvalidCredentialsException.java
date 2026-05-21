package com.neat.sgcbackofficebackend.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class InvalidCredentialsException extends RuntimeException {

    public enum Reason {
        USER_NOT_FOUND,
        INVALID_PASSWORD
    }

    private final Reason reason;
    private final UUID companyId;
    private final String login;
    private final UUID userId;

    private InvalidCredentialsException(Reason reason, UUID companyId, String login, UUID userId) {
        super("Login, senha ou empresa inválidos.");
        this.reason = reason;
        this.companyId = companyId;
        this.login = login;
        this.userId = userId;
    }

    public static InvalidCredentialsException userNotFound(UUID companyId, String login) {
        return new InvalidCredentialsException(Reason.USER_NOT_FOUND, companyId, login, null);
    }

    public static InvalidCredentialsException invalidPassword(UUID companyId, String login, UUID userId) {
        return new InvalidCredentialsException(Reason.INVALID_PASSWORD, companyId, login, userId);
    }

    public Reason getReason() {
        return reason;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public String getLogin() {
        return login;
    }

    public UUID getUserId() {
        return userId;
    }
}
