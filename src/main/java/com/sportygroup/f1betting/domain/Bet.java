package com.sportygroup.f1betting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

/**
 * A single bet: "driver {@code driverNumber} wins event {@code eventId}", for {@code amount} EUR
 * at fixed {@code odds}. The bet owns its own rules (payout calculation, settlement), so the
 * services cannot accidentally put it into an invalid state.
 */
@Entity
@Table(name = "bet")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private String eventId;

    @Column(name = "driver_number", nullable = false, updatable = false)
    private int driverNumber;

    /** Stake in EUR. */
    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false)
    private int odds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatus status;

    /** Money paid to the user: amount x odds if WON, 0 if LOST, null while PENDING. */
    @Column(precision = 12, scale = 2)
    private BigDecimal payout;

    @Column(name = "placed_at", nullable = false, updatable = false)
    private Instant placedAt;

    @Column(name = "settled_at")
    private Instant settledAt;

    protected Bet() {
        // required by JPA
    }

    private Bet(Long userId, String eventId, int driverNumber, BigDecimal amount, int odds, Instant placedAt) {
        this.userId = Objects.requireNonNull(userId);
        this.eventId = Objects.requireNonNull(eventId);
        this.driverNumber = driverNumber;
        this.amount = Objects.requireNonNull(amount).setScale(2, RoundingMode.UNNECESSARY);
        this.odds = odds;
        this.status = BetStatus.PENDING;
        this.placedAt = Objects.requireNonNull(placedAt);
    }

    /** Creates a new PENDING bet. */
    public static Bet place(Long userId, String eventId, int driverNumber, BigDecimal amount, int odds, Instant placedAt) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Bet amount must be positive");
        }
        return new Bet(userId, eventId, driverNumber, amount, odds, placedAt);
    }

    /** What the user receives if this bet wins: stake x odds. */
    public BigDecimal potentialPayout() {
        return amount.multiply(BigDecimal.valueOf(odds)).setScale(2, RoundingMode.UNNECESSARY);
    }

    /**
     * Marks the bet WON or LOST for the given winner.
     *
     * @return the amount to credit to the user (0 if lost)
     * @throws IllegalStateException if the bet was already settled
     */
    public BigDecimal settle(int winningDriverNumber, Instant settledAt) {
        if (status != BetStatus.PENDING) {
            throw new IllegalStateException("Bet " + id + " is already settled");
        }
        boolean won = driverNumber == winningDriverNumber;
        this.status = won ? BetStatus.WON : BetStatus.LOST;
        this.payout = won ? potentialPayout() : BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);
        this.settledAt = settledAt;
        return payout;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getEventId() {
        return eventId;
    }

    public int getDriverNumber() {
        return driverNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public int getOdds() {
        return odds;
    }

    public BetStatus getStatus() {
        return status;
    }

    public BigDecimal getPayout() {
        return payout;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
