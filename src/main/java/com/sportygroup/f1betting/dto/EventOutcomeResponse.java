package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Summary returned after all bets on an event have been settled.
 *
 * @param eventId settled event identifier
 * @param winningDriverNumber winning driver's number
 * @param settledAt time the outcome was recorded
 * @param betsSettled number of bets processed
 * @param betsWon number of winning bets
 * @param betsLost number of losing bets
 * @param totalPayout total EUR paid to winners
 */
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
