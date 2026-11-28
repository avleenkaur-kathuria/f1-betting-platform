package com.sportygroup.f1betting.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/** Generates the supported fixed odds values for a driver market. */
@Component
public class OddsGenerator {

    static final int MIN_ODDS = 2;
    static final int MAX_ODDS = 4;

    /**
     * Returns a randomly selected odds value: 2, 3, or 4.
     *
     * @return the generated odds value
     */
    public int nextOdds() {
        return ThreadLocalRandom.current().nextInt(MIN_ODDS, MAX_ODDS + 1);
    }
}
