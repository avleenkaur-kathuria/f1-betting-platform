package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Summary of a settlement.
 *
 * @param betsWon     bets on the winning driver (marked WON and paid)
 * @param betsLost    bets on any other driver (marked LOST)
 * @param totalPayout total EUR credited to users' balances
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
