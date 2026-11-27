package com.sportygroup.f1betting.provider.openf1;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.exception.EventProviderException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests the OpenF1 adapter against a fake HTTP server - no real network calls.
 */
class OpenF1EventProviderTest {

    private static final String BASE_URL = "https://openf1.test/v1";

    private MockRestServiceServer server;
    private OpenF1EventProvider provider;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        provider = new OpenF1EventProvider(builder.build());
    }

    @Test
    void findEvents_translatesFiltersToOpenF1FormatAndMapsSessions() {
        server.expect(requestTo(BASE_URL + "/sessions?session_type=Race&year=2023&country_name=United%20States"))
                .andRespond(withSuccess("""
                        [{"session_key": 9222, "session_name": "Race", "session_type": "Race", "year": 2023,
                          "country_name": "United States", "location": "Austin", "meeting_key": 1219,
                          "date_start": "2023-10-22T19:00:00+00:00", "date_end": "2023-10-22T21:00:00+00:00",
                          "is_cancelled": false}]
                        """, MediaType.APPLICATION_JSON));

        List<F1Event> events = provider.findEvents(new EventFilter(SessionType.RACE, 2023, "united   STATES"));

        assertThat(events).containsExactly(new F1Event("9222", "Race", SessionType.RACE, 2023, "United States",
                "Austin", Instant.parse("2023-10-22T19:00:00Z"), Instant.parse("2023-10-22T21:00:00Z"), false));
        server.verify();
    }

    @Test
    void findEvents_withoutFilters_callsSessionsWithoutQueryParameters() {
        server.expect(requestTo(BASE_URL + "/sessions")).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThat(provider.findEvents(new EventFilter(null, null, null))).isEmpty();
        server.verify();
    }

    @Test
    void findEvents_whenOpenF1Answers404_returnsEmptyList() {
        server.expect(requestTo(BASE_URL + "/sessions?year=1990"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"detail\":\"No results found.\"}"));

        assertThat(provider.findEvents(new EventFilter(null, 1990, null))).isEmpty();
    }

    @Test
    void findEvents_whenRateLimited_throwsEventProviderException() {
        server.expect(requestTo(BASE_URL + "/sessions")).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThatThrownBy(() -> provider.findEvents(new EventFilter(null, null, null)))
                .isInstanceOf(EventProviderException.class)
                .hasMessageContaining("rate limit");
    }

    @Test
    void findEvents_whenServerError_throwsEventProviderException() {
        server.expect(requestTo(BASE_URL + "/sessions")).andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        assertThatThrownBy(() -> provider.findEvents(new EventFilter(null, null, null)))
                .isInstanceOf(EventProviderException.class);
    }

    @Test
    void findDriversByEventIds_fetchesAllSessionsInOneCallAndGroupsAndDeduplicates() {
        server.expect(requestTo(BASE_URL + "/drivers?session_key=100&session_key=200&session_key=300"))
                .andRespond(withSuccess("""
                        [{"session_key": 100, "driver_number": 44, "full_name": "Lewis HAMILTON"},
                         {"session_key": 100, "driver_number": 1,  "full_name": "Max VERSTAPPEN"},
                         {"session_key": 100, "driver_number": 44, "full_name": "Lewis HAMILTON"},
                         {"session_key": 200, "driver_number": 16, "full_name": null, "broadcast_name": "C LECLERC"}]
                        """, MediaType.APPLICATION_JSON));

        Map<String, List<Driver>> drivers = provider.findDriversByEventIds(List.of("100", "200", "300"));

        assertThat(drivers).containsOnlyKeys("100", "200", "300");
        assertThat(drivers.get("100")).containsExactly(new Driver(1, "Max VERSTAPPEN"), new Driver(44, "Lewis HAMILTON"));
        assertThat(drivers.get("200")).containsExactly(new Driver(16, "C LECLERC"));
        assertThat(drivers.get("300")).isEmpty();
        server.verify();
    }
}
