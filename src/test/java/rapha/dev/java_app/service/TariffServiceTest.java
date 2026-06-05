package rapha.dev.java_app.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.TariffType;
import rapha.dev.java_app.domain.repository.TariffRepository;
import rapha.dev.java_app.dto.request.TariffRequest;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TariffServiceTest {

    @Mock
    private TariffRepository tariffRepository;

    @InjectMocks
    private TariffService tariffService;

    @Test
    void createTariffVersion_flatRate_success() {
        TariffRequest request = new TariffRequest(
                "Water Flat v2", MeterType.WATER, TariffType.FLAT_RATE,
                BigDecimal.valueOf(500), BigDecimal.valueOf(18), BigDecimal.valueOf(5),
                BigDecimal.valueOf(350), LocalDate.of(2025, 7, 1), null
        );
        when(tariffRepository.findTopByMeterTypeOrderByVersionNoDesc(MeterType.WATER))
                .thenReturn(Optional.of(TestFixtures.flatWaterTariff()));
        when(tariffRepository.findByMeterTypeOrderByVersionNoDesc(MeterType.WATER))
                .thenReturn(List.of(TestFixtures.flatWaterTariff()));
        when(tariffRepository.save(any(Tariff.class))).thenAnswer(invocation -> {
            Tariff saved = invocation.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        assertThat(tariffService.createTariffVersion(request).versionNo()).isEqualTo(2);
    }

    @Test
    void createTariffVersion_tierMissingTiers() {
        TariffRequest request = new TariffRequest(
                "Electricity", MeterType.ELECTRICITY, TariffType.TIER_BASED,
                BigDecimal.valueOf(1000), BigDecimal.valueOf(18), BigDecimal.valueOf(5),
                null, LocalDate.now(), List.of()
        );

        assertThatThrownBy(() -> tariffService.createTariffVersion(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("at least one tier");
    }

    @Test
    void findActiveTariffForBilling_notFound() {
        when(tariffRepository.findActiveTariffsForDate(MeterType.WATER, LocalDate.now()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> tariffService.findActiveTariffForBilling(MeterType.WATER, LocalDate.now()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getActiveTariff_usesTodayWhenDateNull() {
        Tariff tariff = TestFixtures.flatWaterTariff();
        when(tariffRepository.findActiveTariffsForDate(MeterType.WATER, LocalDate.now()))
                .thenReturn(List.of(tariff));

        assertThat(tariffService.getActiveTariff(MeterType.WATER, null).id()).isEqualTo(40L);
    }

    @Test
    void getAllTariffs() {
        when(tariffRepository.findAllByOrderByMeterTypeAscVersionNoDesc())
                .thenReturn(List.of(TestFixtures.flatWaterTariff()));

        assertThat(tariffService.getAllTariffs()).hasSize(1);
    }
}
