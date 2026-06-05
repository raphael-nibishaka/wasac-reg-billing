package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.dto.response.MeterResponse;
import rapha.dev.java_app.service.MeterService;
import rapha.dev.java_app.support.TestFixtures;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MeterControllerTest {

    @Mock
    private MeterService meterService;

    @InjectMocks
    private MeterController meterController;

    @Test
    void getMeterByNumber() {
        when(meterService.getMeterByNumber("WM-10001")).thenReturn(
                new MeterResponse(20L, "WM-10001", MeterType.WATER, LocalDate.now(),
                        MeterStatus.ACTIVE, 10L, "Jane Customer")
        );

        assertThat(meterController.getMeterByNumber("WM-10001").meterNumber()).isEqualTo("WM-10001");
    }

    @Test
    void updateMeterStatus() {
        when(meterService.updateMeterStatus(20L, MeterStatus.INACTIVE)).thenReturn(
                new MeterResponse(20L, "WM-10001", MeterType.WATER, LocalDate.now(),
                        MeterStatus.INACTIVE, 10L, "Jane Customer")
        );

        assertThat(meterController.updateMeterStatus(20L, MeterStatus.INACTIVE).status())
                .isEqualTo(MeterStatus.INACTIVE);
    }
}
