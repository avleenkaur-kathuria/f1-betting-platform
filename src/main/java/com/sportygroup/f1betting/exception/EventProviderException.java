package com.sportygroup.f1betting.exception;

/** Indicates a failure while retrieving F1 data from an external provider. */
public class EventProviderException extends RuntimeException {

    /**
     * Creates an exception with a provider failure message and its underlying cause.
     *
     * @param message explanation of the provider failure
     * @param cause underlying request or conversion failure
     */
    public EventProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
