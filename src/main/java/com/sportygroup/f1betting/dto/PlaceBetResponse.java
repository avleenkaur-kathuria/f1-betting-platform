package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;

/**
 * @param userBalance the user's balance in EUR after the stake was taken
 */
public record PlaceBetResponse(BetResponse bet, BigDecimal userBalance) {
}
