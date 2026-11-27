package com.sportygroup.f1betting.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component
public class OddsGenerator {

    static final int MIN_ODDS = 2;
    static final int MAX_ODDS = 4;

    public int nextOdds() {
        return ThreadLocalRandom.current().nextInt(MIN_ODDS, MAX_ODDS + 1);
    }
}
