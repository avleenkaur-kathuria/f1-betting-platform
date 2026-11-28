package com.sportygroup.f1betting.exception;

/** Base exception for a request that conflicts with the current resource state. */
public abstract class ConflictException extends RuntimeException {

    /**
     * Creates the exception with a message describing the conflict.
     *
     * @param message explanation of the conflict
     */
    protected ConflictException(String message) {
        super(message);
    }
}
