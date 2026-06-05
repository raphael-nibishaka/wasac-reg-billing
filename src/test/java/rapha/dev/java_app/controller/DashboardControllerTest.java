package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.dto.response.DashboardStatsResponse;
import rapha.dev.java_app.service.DashboardService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void getStats() {
        when(dashboardService.getStats()).thenReturn(new DashboardStatsResponse(
                100, 80, 5, 10, 3, 200, 7,
                BigDecimal.valueOf(50000), 4
        ));

        DashboardStatsResponse stats = dashboardController.getStats();

        assertThat(stats.totalCustomers()).isEqualTo(100);
        assertThat(stats.pendingBills()).isEqualTo(5);
    }
}
