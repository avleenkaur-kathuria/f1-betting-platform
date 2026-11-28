package com.sportygroup.f1betting.exception;

/** Indicates that an event has already been settled and cannot be changed. */
public class EventAlreadySettledException extends ConflictException {

    /**
     * Creates an exception for the event that was already settled.
     *
     * @param eventId identifier of the settled event
     */
    public EventAlreadySettledException(String eventId) {
        super("Event " + eventId + " already has an outcome; it cannot be bet on or settled again");
    }
}
