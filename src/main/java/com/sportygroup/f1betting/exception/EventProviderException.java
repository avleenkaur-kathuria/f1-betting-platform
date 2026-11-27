package com.sportygroup.f1betting.exception;

/**
 * The external F1 event provider is unreachable, rate-limited or returned an error.
 * Mapped to HTTP 503 by {@link GlobalExceptionHandler}.
 */
public class EventProviderException extends RuntimeException {

    public EventProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
