package com.sportygroup.f1betting.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class OddsGeneratorTest {

    @Test
    void producesOnly2_3_or_4_andEventuallyAllOfThem() {
        OddsGenerator generator = new OddsGenerator();
        Set<Integer> seen = new HashSet<>();

        for (int i = 0; i < 1_000; i++) {
            seen.add(generator.nextOdds());
        }

        assertThat(seen).containsExactlyInAnyOrder(2, 3, 4);
    }
}
