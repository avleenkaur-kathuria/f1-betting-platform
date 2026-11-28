package com.sportygroup.f1betting.exception;

/** Indicates that a selected driver is not participating in the requested event. */
public class DriverNotInEventException extends BusinessRuleViolationException {

    /**
     * Creates an exception for the event and non-participating driver.
     *
     * @param eventId event identifier
     * @param driverNumber number of the driver not in the event
     */
    public DriverNotInEventException(String eventId, int driverNumber) {
        super("Driver " + driverNumber + " does not take part in event " + eventId);
    }
}
