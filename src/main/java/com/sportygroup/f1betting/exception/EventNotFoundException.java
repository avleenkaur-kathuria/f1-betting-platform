package com.sportygroup.f1betting.exception;

public class EventNotFoundException extends ResourceNotFoundException {

    public EventNotFoundException(String eventId) {
        super("Event " + eventId + " not found or has no drivers");
    }
}
