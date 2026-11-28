package com.sportygroup.f1betting.domain;

/**
 * Driver details required to build an event's betting market.
 *
 * @param driverNumber unique number used to identify the driver in the event
 * @param fullName driver's display name
 */
public record Driver(int driverNumber, String fullName) {
}
