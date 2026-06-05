package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;
    private final BillRepository billRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        BigDecimal totalOutstanding = billRepository.sumOutstandingBalance();
        if (totalOutstanding == null) {
            totalOutstanding = BigDecimal.ZERO;
        }

        return new DashboardStatsResponse(
                customerRepository.countByStatus(CustomerStatus.ACTIVE),
                meterRepository.countByStatus(MeterStatus.ACTIVE),
                billRepository.countByStatus(BillStatus.PENDING),
                billRepository.countByStatus(BillStatus.APPROVED),
                billRepository.countByStatus(BillStatus.OVERDUE),
                billRepository.countByStatus(BillStatus.PAID),
                meterReadingRepository.countUnbilledReadings(),
                totalOutstanding,
                paymentRepository.countByPaymentDate(LocalDate.now())
        );
    }
}
