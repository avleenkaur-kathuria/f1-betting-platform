package com.sportygroup.f1betting.exception;

/**
 * The request conflicts with the current state (e.g. event already settled). Mapped to HTTP 409.
 */
public abstract class ConflictException extends RuntimeException {

    protected ConflictException(String message) {
        super(message);
    }
}
