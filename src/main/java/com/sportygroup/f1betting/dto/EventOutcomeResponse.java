package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record EventOutcomeResponse(
        String eventId,
        int winningDriverNumber,
        Instant settledAt,
        int betsSettled,
        int betsWon,
        int betsLost,
        BigDecimal totalPayout
) {
}
