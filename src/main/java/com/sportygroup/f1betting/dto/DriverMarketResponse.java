package com.sportygroup.f1betting.dto;

/**
 * One selection in an event's driver market: "this driver wins, at these odds".
 */
public record DriverMarketResponse(int driverNumber, String fullName, int odds) {
}
