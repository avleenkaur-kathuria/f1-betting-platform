package com.sportygroup.f1betting.domain;

/**
 * A driver taking part in an event.
 *
 * @param driverNumber the driver's racing number - this is the "ID Number" users bet on
 */
public record Driver(int driverNumber, String fullName) {
}
