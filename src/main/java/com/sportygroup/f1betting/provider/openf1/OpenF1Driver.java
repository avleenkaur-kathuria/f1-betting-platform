package com.sportygroup.f1betting.provider.openf1;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Raw JSON shape of one item from OpenF1 {@code GET /v1/drivers}.
 * Only used inside this package - it is converted to our own {@code Driver}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record OpenF1Driver(
        @JsonProperty("session_key") Integer sessionKey,
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("broadcast_name") String broadcastName
) {
}
