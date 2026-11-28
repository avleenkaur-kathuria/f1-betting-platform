package com.sportygroup.f1betting.domain;

import io.swagger.v3.oas.annotations.media.Schema;

/** Lifecycle states of a bet. */
@Schema(description = """
        Bet lifecycle status:
        * `PENDING` - stake deducted, waiting for the event outcome
        * `WON` - selected driver won; `amount × odds` credited to the user's balance (final)
        * `LOST` - selected driver did not win; stake is not returned (final)""")
public enum BetStatus {
    /** Bet is awaiting its event result. */
    PENDING,
    /** Selected driver won the event and the payout was credited. */
    WON,
    /** Selected driver did not win the event. */
    LOST
}
