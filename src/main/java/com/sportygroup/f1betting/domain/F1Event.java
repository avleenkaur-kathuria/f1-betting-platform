package com.sportygroup.f1betting.domain;

import java.time.Instant;

/**
 * Provider-independent representation of an F1 event (an OpenF1 session).
 *
 * @param id provider-assigned event identifier
 * @param name display name
 * @param sessionType practice, qualifying, or race
 * @param year season year
 * @param country event country
 * @param location event location
 * @param startTime scheduled start time
 * @param endTime scheduled end time
 * @param cancelled whether the event was cancelled
 */
public record F1Event(
        String id,
        String name,
        SessionType sessionType,
        int year,
        String country,
        String location,
        Instant startTime,
        Instant endTime,
        boolean cancelled
) {
}
