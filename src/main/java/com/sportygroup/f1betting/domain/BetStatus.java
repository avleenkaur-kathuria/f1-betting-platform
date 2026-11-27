package com.sportygroup.f1betting.domain;

public enum BetStatus {
    /** Placed, event outcome not known yet. */
    PENDING,
    /** The chosen driver won: the payout was added to the user's balance. */
    WON,
    /** The chosen driver did not win: the stake is lost. */
    LOST
}
