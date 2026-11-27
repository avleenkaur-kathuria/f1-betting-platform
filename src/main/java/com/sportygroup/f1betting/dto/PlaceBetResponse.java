package com.sportygroup.f1betting.dto;

import java.math.BigDecimal;

public record PlaceBetResponse(BetResponse bet, BigDecimal userBalance) {
}
