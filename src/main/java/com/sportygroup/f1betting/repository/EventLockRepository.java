package com.sportygroup.f1betting.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serialises "place bet" and "settle event" for the SAME event.
 *
 * Without it, this could happen: a bet checks "event not settled yet", then the settlement
 * runs and pays out, then the bet is saved - and stays PENDING forever on a settled event.
 *
 * Uses a PostgreSQL transaction-level advisory lock: it is released automatically when the
 * transaction ends. Different events do not block each other.
 */
@Repository
public class EventLockRepository {

    private final JdbcTemplate jdbcTemplate;

    public EventLockRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Blocks until no other transaction holds the lock for this event. Must run inside a transaction. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lockEvent(String eventId) {
        jdbcTemplate.query("SELECT pg_advisory_xact_lock(hashtext(?))", (ResultSetExtractor<Void>) rs -> null, eventId);
    }
}
