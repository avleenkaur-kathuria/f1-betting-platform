package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;

/**
 * Bet placement result, including the user's balance after the stake is deducted.
 *
 * @param bet details of the newly placed bet
 * @param userBalance user's remaining EUR balance
 */
public record PlaceBetResponse(BetResponse bet, BigDecimal userBalance) {
}
