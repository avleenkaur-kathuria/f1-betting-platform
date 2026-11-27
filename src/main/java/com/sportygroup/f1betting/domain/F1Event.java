package com.sportygroup.f1betting.domain;

import java.time.Instant;

/**
 * An F1 event (called a "session" by OpenF1), in our own provider-independent shape.
 *
 * @param id          provider's event identifier, kept as text so any provider's ID format fits
 * @param name        e.g. "Race", "Sprint", "Practice 1"
 * @param sessionType our normalised session type, or {@code null} if the provider sent an unknown type
 * @param cancelled   true if the event never took place (it has no drivers, so nothing to bet on)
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
