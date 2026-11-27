package com.sportygroup.f1betting.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Produces the odds for a driver winning an event: a random 2, 3 or 4 (as per the brief).
 * Kept in its own class so tests can replace the randomness with fixed values.
 */
@Component
public class OddsGenerator {

    static final int MIN_ODDS = 2;
    static final int MAX_ODDS = 4;

    public int nextOdds() {
        return ThreadLocalRandom.current().nextInt(MIN_ODDS, MAX_ODDS + 1);
    }
}
