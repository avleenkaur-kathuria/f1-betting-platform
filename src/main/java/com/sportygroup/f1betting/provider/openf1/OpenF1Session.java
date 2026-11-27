package com.sportygroup.f1betting.provider.openf1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;

/**
 * Raw JSON shape of one item from OpenF1 {@code GET /v1/sessions}.
 * Only used inside this package - it is converted to our own {@code F1Event}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record OpenF1Session(
        @JsonProperty("session_key") Integer sessionKey,
        @JsonProperty("session_name") String sessionName,
        @JsonProperty("session_type") String sessionType,
        @JsonProperty("year") Integer year,
        @JsonProperty("country_name") String countryName,
        @JsonProperty("location") String location,
        @JsonProperty("date_start") OffsetDateTime dateStart,
        @JsonProperty("date_end") OffsetDateTime dateEnd,
        @JsonProperty("is_cancelled") Boolean cancelled
) {
}
