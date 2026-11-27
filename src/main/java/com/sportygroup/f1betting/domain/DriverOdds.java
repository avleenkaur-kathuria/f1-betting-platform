package com.sportygroup.f1betting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * The stored odds for "driver X wins event Y". Created once, then reused,
 * so the odds a user sees in the event list are the odds they get when betting.
 * Rows are inserted by {@link com.sportygroup.f1betting.repository.DriverOddsRepository#insertIfAbsent},
 * so this entity is read-only from JPA's point of view.
 */
@Entity
@Table(name = "driver_odds")
public class DriverOdds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, updatable = false)
    private String eventId;

    @Column(name = "driver_number", nullable = false, updatable = false)
    private int driverNumber;

    @Column(name = "odds", nullable = false, updatable = false)
    private int odds;

    protected DriverOdds() {
        // required by JPA
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public int getDriverNumber() {
        return driverNumber;
    }

    public int getOdds() {
        return odds;
    }
}
