package com.sportygroup.f1betting.domain;

import java.time.Instant;

// Provider-independent event ("session" in OpenF1). The id is a String so any provider's ids fit.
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
