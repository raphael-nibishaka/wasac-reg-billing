package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.dto.response.MeterReadingResponse;
import rapha.dev.java_app.service.MeterReadingService;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeterReadingControllerTest {

    @Mock
    private MeterReadingService meterReadingService;

    @InjectMocks
    private MeterReadingController meterReadingController;

    @Test
    void getUnbilledReadings() {
        when(meterReadingService.getUnbilledReadings()).thenReturn(List.of(
                new MeterReadingResponse(30L, 20L, "WM-10001", 1L, "Admin User",
                        BigDecimal.valueOf(100), BigDecimal.valueOf(150),
                        LocalDate.of(2025, 6, 1), 6, 2025)
        ));

        assertThat(meterReadingController.getUnbilledReadings()).hasSize(1);
    }

    @Test
    void getReadingsByMeter() {
        when(meterReadingService.getReadingsByMeter(20L)).thenReturn(List.of(
                new MeterReadingResponse(30L, 20L, "WM-10001", 1L, "Admin User",
                        BigDecimal.valueOf(100), BigDecimal.valueOf(150),
                        LocalDate.of(2025, 6, 1), 6, 2025)
        ));

        assertThat(meterReadingController.getReadingsByMeter(20L).getFirst().meterId()).isEqualTo(20L);
    }
}
