package com.sportygroup.f1betting.dto;

/**
 * One driver and the fixed odds offered for that driver to win an event.
 *
 * @param driverNumber driver's event number
 * @param fullName driver's display name
 * @param odds fixed win odds
 */
public record DriverMarketResponse(int driverNumber, String fullName, int odds) {
}
