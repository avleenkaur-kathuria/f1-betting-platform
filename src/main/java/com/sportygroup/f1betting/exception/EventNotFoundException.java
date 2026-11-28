package com.sportygroup.f1betting.exception;

/** Indicates that an event is unknown or has no participating drivers. */
public class EventNotFoundException extends ResourceNotFoundException {

    /**
     * Creates an exception for the missing or unusable event identifier.
     *
     * @param eventId identifier of the missing or unusable event
     */
    public EventNotFoundException(String eventId) {
        super("Event " + eventId + " not found or has no drivers");
    }
}
