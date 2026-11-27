package com.sportygroup.f1betting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "event_outcome")
public class EventOutcome {

    @Id
    @Column(name = "event_id")
    private String eventId;

    @Column(name = "winning_driver_number", nullable = false, updatable = false)
    private int winningDriverNumber;

    @Column(name = "settled_at", nullable = false, updatable = false)
    private Instant settledAt;

    protected EventOutcome() {
    }

    public EventOutcome(String eventId, int winningDriverNumber, Instant settledAt) {
        this.eventId = eventId;
        this.winningDriverNumber = winningDriverNumber;
        this.settledAt = settledAt;
    }

    public String getEventId() {
        return eventId;
    }

    public int getWinningDriverNumber() {
        return winningDriverNumber;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
