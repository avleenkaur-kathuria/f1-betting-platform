package com.sportygroup.f1betting.exception;

public class DriverNotInEventException extends BusinessRuleViolationException {

    public DriverNotInEventException(String eventId, int driverNumber) {
        super("Driver " + driverNumber + " does not take part in event " + eventId);
    }
}
