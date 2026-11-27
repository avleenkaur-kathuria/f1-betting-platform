package com.sportygroup.f1betting.exception;

/**
 * The request is well-formed but breaks a business rule (e.g. not enough balance).
 * Mapped to HTTP 422 Unprocessable Content.
 */
public abstract class BusinessRuleViolationException extends RuntimeException {

    protected BusinessRuleViolationException(String message) {
        super(message);
    }
}
