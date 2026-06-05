package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.TariffType;
import rapha.dev.java_app.dto.response.TariffResponse;
import rapha.dev.java_app.service.TariffService;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TariffControllerTest {

    @Mock
    private TariffService tariffService;

    @InjectMocks
    private TariffController tariffController;

    @Test
    void getAllTariffs() {
        when(tariffService.getAllTariffs()).thenReturn(List.of(
                new TariffResponse(40L, "Water Flat v1", MeterType.WATER, TariffType.FLAT_RATE,
                        BigDecimal.valueOf(500), BigDecimal.valueOf(18), BigDecimal.valueOf(5),
                        BigDecimal.valueOf(350), 1, LocalDate.of(2025, 1, 1), null, true, List.of())
        ));

        assertThat(tariffController.getAllTariffs()).hasSize(1);
    }

    @Test
    void getActiveTariff() {
        when(tariffService.getActiveTariff(MeterType.WATER, null)).thenReturn(
                new TariffResponse(40L, "Water Flat v1", MeterType.WATER, TariffType.FLAT_RATE,
                        BigDecimal.valueOf(500), BigDecimal.valueOf(18), BigDecimal.valueOf(5),
                        BigDecimal.valueOf(350), 1, LocalDate.of(2025, 1, 1), null, true, List.of())
        );

        assertThat(tariffController.getActiveTariff(MeterType.WATER, null).meterType())
                .isEqualTo(MeterType.WATER);
    }
}
