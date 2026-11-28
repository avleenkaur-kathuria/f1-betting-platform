package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.DriverOdds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

/** Database access for persisted event and driver odds. */
public interface DriverOddsRepository extends JpaRepository<DriverOdds, Long> {

    /** Finds stored odds for the supplied event identifiers. */
    List<DriverOdds> findByEventIdIn(Collection<String> eventIds);

    /**
     * Inserts odds unless another request already created odds for this event and driver.
     *
     * @param eventId event identifier
     * @param driverNumber participating driver's number
     * @param odds odds to insert
     * @return number of rows inserted (zero if odds already existed)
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
