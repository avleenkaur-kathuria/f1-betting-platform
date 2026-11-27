package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.DriverOdds;
import com.sportygroup.f1betting.repository.DriverOddsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DriverOddsServiceTest {

    @Mock
    private DriverOddsRepository repository;

    @Mock
    private OddsGenerator oddsGenerator;

    @InjectMocks
    private DriverOddsService service;

    @Test
    void existingOddsAreReused_noNewOddsGenerated() {
        Map<String, List<Driver>> drivers = Map.of("9140", List.of(new Driver(1, "Max VERSTAPPEN")));
        when(repository.findByEventIdIn(drivers.keySet())).thenReturn(List.of(odds("9140", 1, 3)));

        Map<String, Map<Integer, Integer>> result = service.getOrCreateOdds(drivers);

        assertThat(result).isEqualTo(Map.of("9140", Map.of(1, 3)));
        verify(repository, never()).insertIfAbsent(anyString(), anyInt(), anyInt());
        verifyNoInteractions(oddsGenerator);
    }

    @Test
    void missingOddsAreGeneratedStoredAndReadBack() {
        Map<String, List<Driver>> drivers = Map.of("9140", List.of(new Driver(1, "Max VERSTAPPEN"), new Driver(44, "Lewis HAMILTON")));
        when(repository.findByEventIdIn(drivers.keySet()))
                .thenReturn(List.of(odds("9140", 1, 3)))                          // first read: driver 44 missing
                .thenReturn(List.of(odds("9140", 1, 3), odds("9140", 44, 4)));   // after insert
        when(oddsGenerator.nextOdds()).thenReturn(4);

        Map<String, Map<Integer, Integer>> result = service.getOrCreateOdds(drivers);

        verify(repository).insertIfAbsent("9140", 44, 4);
        assertThat(result).isEqualTo(Map.of("9140", Map.of(1, 3, 44, 4)));
    }

    @Test
    void emptyInput_doesNotTouchTheDatabase() {
        assertThat(service.getOrCreateOdds(Map.of())).isEmpty();
        verifyNoInteractions(repository);
    }

    private static DriverOdds odds(String eventId, int driverNumber, int value) {
        DriverOdds odds = BeanUtils.instantiateClass(DriverOdds.class); // calls the protected JPA constructor
        ReflectionTestUtils.setField(odds, "eventId", eventId);
        ReflectionTestUtils.setField(odds, "driverNumber", driverNumber);
        ReflectionTestUtils.setField(odds, "odds", value);
        return odds;
    }
}
