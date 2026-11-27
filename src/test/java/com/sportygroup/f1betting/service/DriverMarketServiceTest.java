package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.exception.DriverNotInEventException;
import com.sportygroup.f1betting.exception.EventNotFoundException;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverMarketServiceTest {

    @Mock
    private F1EventProvider eventProvider;

    @Mock
    private DriverOddsService driverOddsService;

    @InjectMocks
    private DriverMarketService service;

    @Test
    void storedOdds_areUsedWithoutCallingTheProvider() {
        when(driverOddsService.findStoredOdds("9141")).thenReturn(Map.of(44, 3));

        assertThat(service.getOdds("9141", 44)).isEqualTo(3);
        verifyNoInteractions(eventProvider);
    }

    @Test
    void noStoredOdds_createsTheMarketFromTheProvider() {
        List<Driver> drivers = List.of(new Driver(44, "Lewis HAMILTON"));
        when(driverOddsService.findStoredOdds("9141")).thenReturn(Map.of());
        when(eventProvider.findDriversByEventIds(List.of("9141"))).thenReturn(Map.of("9141", drivers));
        when(driverOddsService.getOrCreateOdds(Map.of("9141", drivers))).thenReturn(Map.of("9141", Map.of(44, 2)));

        assertThat(service.getOdds("9141", 44)).isEqualTo(2);
    }

    @Test
    void eventWithoutDrivers_isNotFound() {
        when(driverOddsService.findStoredOdds("404")).thenReturn(Map.of());
        when(eventProvider.findDriversByEventIds(List.of("404"))).thenReturn(Map.of("404", List.of()));

        assertThatThrownBy(() -> service.getOdds("404", 44)).isInstanceOf(EventNotFoundException.class);
    }

    @Test
    void driverNotInMarket_isRejected() {
        when(driverOddsService.findStoredOdds("9141")).thenReturn(Map.of(44, 3));

        assertThatThrownBy(() -> service.getOdds("9141", 99)).isInstanceOf(DriverNotInEventException.class);
    }
}
