package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * @param potentialPayout what the user receives if the bet wins (amount x odds)
 * @param payout          what the user actually received: null while PENDING, 0 if LOST
 */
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
