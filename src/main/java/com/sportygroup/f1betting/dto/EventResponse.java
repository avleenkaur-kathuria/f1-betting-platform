package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.SessionType;

import java.time.Instant;
import java.util.List;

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
