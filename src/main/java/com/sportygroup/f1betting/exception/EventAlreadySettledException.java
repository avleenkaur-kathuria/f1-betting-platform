package com.sportygroup.f1betting.exception;

public class EventAlreadySettledException extends ConflictException {

    public EventAlreadySettledException(String eventId) {
        super("Event " + eventId + " already has an outcome; it cannot be bet on or settled again");
    }
}
