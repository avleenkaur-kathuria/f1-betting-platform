package com.sportygroup.f1betting.integration;

import com.sportygroup.f1betting.TestcontainersConfiguration;
import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

// Full app + real Postgres (Testcontainers); only the F1 provider is mocked.
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class AbstractIntegrationTest {

    static final String EVENT_ID = "9141";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @MockitoBean
    F1EventProvider eventProvider;

    @BeforeEach
    void resetDatabase() {
        jdbcTemplate.update("DELETE FROM bet");
        jdbcTemplate.update("DELETE FROM event_outcome");
        jdbcTemplate.update("DELETE FROM driver_odds");
        jdbcTemplate.update("UPDATE app_user SET balance = 100.00");

        givenEventWithDrivers(EVENT_ID, 1, 11, 44);
    }

    void givenEventWithDrivers(String eventId, int... driverNumbers) {
        List<Driver> drivers = Arrays.stream(driverNumbers)
                .mapToObj(number -> new Driver(number, "Driver " + number))
                .toList();
        when(eventProvider.findDriversByEventIds(anyCollection())).thenAnswer(invocation -> {
            List<String> ids = List.copyOf(invocation.getArgument(0));
            return ids.contains(eventId) ? Map.of(eventId, drivers) : Map.of();
        });
    }

    BigDecimal balanceOf(long userId) {
        return jdbcTemplate.queryForObject("SELECT balance FROM app_user WHERE id = ?", BigDecimal.class, userId);
    }

    int storedOdds(String eventId, int driverNumber) {
        return jdbcTemplate.queryForObject("SELECT odds FROM driver_odds WHERE event_id = ? AND driver_number = ?",
                Integer.class, eventId, driverNumber);
    }

    static String betJson(long userId, String eventId, int driverNumber, String amount) {
        return """
                {"userId": %d, "eventId": "%s", "driverNumber": %d, "amount": %s}
                """.formatted(userId, eventId, driverNumber, amount);
    }
}
