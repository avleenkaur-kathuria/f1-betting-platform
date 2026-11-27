package com.sportygroup.f1betting.exception;

/**
 * Something the client asked for does not exist. Mapped to HTTP 404.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
