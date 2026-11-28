package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.SessionType;

import java.time.Instant;
import java.util.List;

/**
 * Event details returned by the API, together with the drivers and their odds.
 *
 * @param eventId provider-assigned event identifier
 * @param name display name
 * @param sessionType practice, qualifying, or race
 * @param year season year
 * @param country country where the event takes place
 * @param location event location
 * @param startTime scheduled start time
 * @param endTime scheduled end time
 * @param driverMarket participating drivers and their fixed odds
 */
public record EventResponse(
        String eventId,
        String name,
        SessionType sessionType,
        int year,
        String country,
        String location,
        Instant startTime,
        Instant endTime,
        List<DriverMarketResponse> driverMarket
) {
}
