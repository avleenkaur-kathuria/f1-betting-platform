package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.DriverOdds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DriverOddsRepository extends JpaRepository<DriverOdds, Long> {

    List<DriverOdds> findByEventIdIn(Collection<String> eventIds);

    /**
     * Inserts odds unless a row for (event, driver) already exists.
     * "ON CONFLICT DO NOTHING" makes this safe when two requests list the same event at
     * the same time: the first one wins and both end up reading the same stored odds.
     *
     * @return 1 if a row was inserted, 0 if it already existed
     */
    @Modifying
    @Query(value = """
            INSERT INTO driver_odds (event_id, driver_number, odds)
            VALUES (:eventId, :driverNumber, :odds)
            ON CONFLICT (event_id, driver_number) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("eventId") String eventId,
                       @Param("driverNumber") int driverNumber,
                       @Param("odds") int odds);
}
