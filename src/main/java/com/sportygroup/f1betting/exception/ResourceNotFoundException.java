package com.sportygroup.f1betting.exception;

/** Base exception for requests that reference a missing resource. */
public abstract class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates the exception with a message describing the missing resource.
     *
     * @param message explanation of which resource was not found
     */
    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
