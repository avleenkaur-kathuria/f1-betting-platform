package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record BetResponse(
        Long betId,
        Long userId,
        String eventId,
        int driverNumber,
        BigDecimal amount,
        int odds,
        BigDecimal potentialPayout,
        BetStatus status,
        BigDecimal payout,
        Instant placedAt,
        Instant settledAt
) {

    public static BetResponse from(Bet bet) {
        return new BetResponse(
                bet.getId(),
                bet.getUserId(),
                bet.getEventId(),
                bet.getDriverNumber(),
                bet.getAmount(),
                bet.getOdds(),
                bet.potentialPayout(),
                bet.getStatus(),
                bet.getPayout(),
                bet.getPlacedAt(),
                bet.getSettledAt());
    }
}
