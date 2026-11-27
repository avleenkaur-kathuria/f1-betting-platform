package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.DriverOdds;
import com.sportygroup.f1betting.repository.DriverOddsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hands out the odds for each (event, driver) pair, generating and storing them the first time.
 */
@Service
public class DriverOddsService {

    private final DriverOddsRepository repository;
    private final OddsGenerator oddsGenerator;

    public DriverOddsService(DriverOddsRepository repository, OddsGenerator oddsGenerator) {
        this.repository = repository;
        this.oddsGenerator = oddsGenerator;
    }

    /**
     * @param driversByEvent drivers per event ID
     * @return odds per event ID, then per driver number
     */
    @Transactional
    public Map<String, Map<Integer, Integer>> getOrCreateOdds(Map<String, List<Driver>> driversByEvent) {
        if (driversByEvent.isEmpty()) {
            return Map.of();
        }

        Map<String, Map<Integer, Integer>> odds = loadOdds(driversByEvent);

        boolean createdAny = false;
        for (Map.Entry<String, List<Driver>> entry : driversByEvent.entrySet()) {
            Map<Integer, Integer> eventOdds = odds.getOrDefault(entry.getKey(), Map.of());
            for (Driver driver : entry.getValue()) {
                if (!eventOdds.containsKey(driver.driverNumber())) {
                    repository.insertIfAbsent(entry.getKey(), driver.driverNumber(), oddsGenerator.nextOdds());
                    createdAny = true;
                }
            }
        }

        // Re-read so we return what is actually stored (another request may have inserted first).
        return createdAny ? loadOdds(driversByEvent) : odds;
    }

    /** Stored odds of one event, per driver number. Empty if the market was never created. */
    @Transactional(readOnly = true)
    public Map<Integer, Integer> findStoredOdds(String eventId) {
        Map<Integer, Integer> odds = new HashMap<>();
        for (DriverOdds row : repository.findByEventIdIn(List.of(eventId))) {
            odds.put(row.getDriverNumber(), row.getOdds());
        }
        return odds;
    }

    private Map<String, Map<Integer, Integer>> loadOdds(Map<String, List<Driver>> driversByEvent) {
        Map<String, Map<Integer, Integer>> odds = new HashMap<>();
        for (DriverOdds row : repository.findByEventIdIn(driversByEvent.keySet())) {
            odds.computeIfAbsent(row.getEventId(), id -> new HashMap<>())
                    .put(row.getDriverNumber(), row.getOdds());
        }
        return odds;
    }
}
