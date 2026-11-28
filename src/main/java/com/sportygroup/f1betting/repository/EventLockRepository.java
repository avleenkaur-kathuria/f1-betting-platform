package com.sportygroup.f1betting.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Per-event lock so a bet can't be placed while the same event is being settled
 * (otherwise the bet could end up PENDING on a settled event).
 * Postgres advisory lock, released when the transaction ends.
 */
/** Acquires a PostgreSQL transaction-scoped lock for an event. */
@Repository
public class EventLockRepository {

    private final JdbcTemplate jdbcTemplate;

    public EventLockRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Locks an event until the active transaction completes.
     *
     * @param eventId identifier of the event to lock
     * @throws org.springframework.transaction.IllegalTransactionStateException if no transaction is active
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void lockEvent(String eventId) {
        jdbcTemplate.query("SELECT pg_advisory_xact_lock(hashtext(?))", (ResultSetExtractor<Void>) rs -> null, eventId);
    }
}
