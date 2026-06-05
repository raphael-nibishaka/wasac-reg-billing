package rapha.dev.java_app.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.repository.BillRepository;
import rapha.dev.java_app.domain.repository.CustomerRepository;
import rapha.dev.java_app.domain.repository.MeterReadingRepository;
import rapha.dev.java_app.domain.repository.MeterRepository;
import rapha.dev.java_app.domain.repository.PaymentRepository;
import rapha.dev.java_app.dto.response.DashboardStatsResponse;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private MeterRepository meterRepository;
    @Mock
    private BillRepository billRepository;
    @Mock
    private MeterReadingRepository meterReadingRepository;
    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getStats_returnsAggregatedCounts() {
        when(customerRepository.countByStatus(CustomerStatus.ACTIVE)).thenReturn(100L);
        when(meterRepository.countByStatus(MeterStatus.ACTIVE)).thenReturn(80L);
        when(billRepository.countByStatus(BillStatus.PENDING)).thenReturn(5L);
        when(billRepository.countByStatus(BillStatus.APPROVED)).thenReturn(10L);
        when(billRepository.countByStatus(BillStatus.OVERDUE)).thenReturn(3L);
        when(billRepository.countByStatus(BillStatus.PAID)).thenReturn(200L);
        when(meterReadingRepository.countUnbilledReadings()).thenReturn(7L);
        when(billRepository.sumOutstandingBalance()).thenReturn(BigDecimal.valueOf(50000));
        when(paymentRepository.countByPaymentDate(LocalDate.now())).thenReturn(4L);

        DashboardStatsResponse stats = dashboardService.getStats();

        assertThat(stats.totalCustomers()).isEqualTo(100);
        assertThat(stats.activeMeters()).isEqualTo(80);
        assertThat(stats.pendingBills()).isEqualTo(5);
        assertThat(stats.unbilledReadings()).isEqualTo(7);
        assertThat(stats.totalOutstanding()).isEqualByComparingTo("50000");
        assertThat(stats.paymentsToday()).isEqualTo(4);
    }

    @Test
    void getStats_nullOutstandingDefaultsToZero() {
        when(customerRepository.countByStatus(CustomerStatus.ACTIVE)).thenReturn(0L);
        when(meterRepository.countByStatus(MeterStatus.ACTIVE)).thenReturn(0L);
        when(billRepository.countByStatus(BillStatus.PENDING)).thenReturn(0L);
        when(billRepository.countByStatus(BillStatus.APPROVED)).thenReturn(0L);
        when(billRepository.countByStatus(BillStatus.OVERDUE)).thenReturn(0L);
        when(billRepository.countByStatus(BillStatus.PAID)).thenReturn(0L);
        when(meterReadingRepository.countUnbilledReadings()).thenReturn(0L);
        when(billRepository.sumOutstandingBalance()).thenReturn(null);
        when(paymentRepository.countByPaymentDate(LocalDate.now())).thenReturn(0L);

        DashboardStatsResponse stats = dashboardService.getStats();

        assertThat(stats.totalOutstanding()).isEqualByComparingTo("0");
    }
}
