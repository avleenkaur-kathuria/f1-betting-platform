package com.sportygroup.f1betting.exception;

/**
 * The event does not exist at the provider, or has no drivers (e.g. it was cancelled).
 */
public class EventNotFoundException extends ResourceNotFoundException {

    public EventNotFoundException(String eventId) {
        super("Event " + eventId + " not found or has no drivers");
    }
}
