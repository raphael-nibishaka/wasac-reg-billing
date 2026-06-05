package rapha.dev.java_app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.domain.repository.BillRepository;
import rapha.dev.java_app.domain.repository.MeterReadingRepository;
import rapha.dev.java_app.dto.request.GenerateBillRequest;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;
    @Mock
    private MeterReadingRepository meterReadingRepository;
    @Mock
    private TariffService tariffService;
    @Mock
    private BillingCalculator billingCalculator;
    @Mock
    private CustomerAccessGuard customerAccessGuard;
    @Mock
    private NotificationService notificationService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private BillService billService;

    private Customer customer;
    private Meter meter;
    private MeterReading reading;
    private Tariff tariff;
    private Bill bill;

    @BeforeEach
    void setUp() {
        customer = TestFixtures.activeCustomer();
        meter = TestFixtures.activeMeter(customer);
        reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        tariff = TestFixtures.flatWaterTariff();
        bill = TestFixtures.pendingBill(customer, meter, reading, tariff);
    }

    @Test
    void generateBill_success() {
        when(meterReadingRepository.findById(30L)).thenReturn(Optional.of(reading));
        when(billRepository.existsByReadingId(30L)).thenReturn(false);
        when(tariffService.findActiveTariffForBilling(meter.getMeterType(), reading.getReadingDate())).thenReturn(tariff);
        when(billingCalculator.calculateConsumptionCharge(tariff, BigDecimal.valueOf(50))).thenReturn(BigDecimal.valueOf(17500));
        when(billingCalculator.calculateTax(any(), any())).thenReturn(BigDecimal.valueOf(3240));
        when(billRepository.save(any(Bill.class))).thenAnswer(invocation -> {
            Bill saved = invocation.getArgument(0);
            saved.setId(50L);
            return saved;
        });

        BillResponse response = billService.generateBill(new GenerateBillRequest(30L, 30));

        assertThat(response.status()).isEqualTo(BillStatus.PENDING);
        assertThat(response.unitsConsumed()).isEqualByComparingTo("50");
        verify(billRepository).save(any(Bill.class));
        verify(emailService).sendBillGeneratedEmail(
                org.mockito.ArgumentMatchers.eq(customer.getEmail()),
                org.mockito.ArgumentMatchers.eq(customer.getFullName()),
                org.mockito.ArgumentMatchers.eq("June 2025"),
                org.mockito.ArgumentMatchers.eq("21,240.00"),
                org.mockito.ArgumentMatchers.anyString()
        );
    }

    @Test
    void generateBill_readingNotFound() {
        when(meterReadingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billService.generateBill(new GenerateBillRequest(99L, 30)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void generateBill_alreadyBilled() {
        when(meterReadingRepository.findById(30L)).thenReturn(Optional.of(reading));
        when(billRepository.existsByReadingId(30L)).thenReturn(true);

        assertThatThrownBy(() -> billService.generateBill(new GenerateBillRequest(30L, 30)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void generateBill_inactiveCustomer() {
        customer.setStatus(CustomerStatus.INACTIVE);
        when(meterReadingRepository.findById(30L)).thenReturn(Optional.of(reading));
        when(billRepository.existsByReadingId(30L)).thenReturn(false);

        assertThatThrownBy(() -> billService.generateBill(new GenerateBillRequest(30L, 30)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Inactive customers");
    }

    @Test
    void approveBill_success() {
        when(billRepository.findById(50L)).thenReturn(Optional.of(bill));
        when(billRepository.save(bill)).thenReturn(bill);

        BillResponse response = billService.approveBill(50L);

        assertThat(response.status()).isEqualTo(BillStatus.APPROVED);
    }

    @Test
    void approveBill_notPending() {
        bill.setStatus(BillStatus.APPROVED);
        when(billRepository.findById(50L)).thenReturn(Optional.of(bill));

        assertThatThrownBy(() -> billService.approveBill(50L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Only pending bills");
    }

    @Test
    void cancelBill_pending_success() {
        when(billRepository.findById(50L)).thenReturn(Optional.of(bill));

        billService.cancelBill(50L);

        verify(billRepository).delete(bill);
    }

    @Test
    void cancelBill_notPending() {
        bill.setStatus(BillStatus.APPROVED);
        when(billRepository.findById(50L)).thenReturn(Optional.of(bill));

        assertThatThrownBy(() -> billService.cancelBill(50L))
                .isInstanceOf(BusinessRuleException.class);

        verify(billRepository, never()).delete(any());
    }

    @Test
    void markOverdueBills_updatesApprovedPastDueAndAppliesPenalty() {
        Bill overdueCandidate = TestFixtures.approvedBill(customer, meter, reading, tariff);
        BigDecimal originalOutstanding = overdueCandidate.getOutstandingBalance();
        when(billRepository.findByStatusAndDueDateBeforeOrderByDueDateAsc(BillStatus.APPROVED, LocalDate.now()))
                .thenReturn(List.of(overdueCandidate));
        when(billingCalculator.calculatePenalty(originalOutstanding, tariff.getPenaltyPercentage()))
                .thenReturn(BigDecimal.valueOf(1091.50));
        when(billRepository.save(overdueCandidate)).thenReturn(overdueCandidate);

        int updated = billService.markOverdueBills();

        assertThat(updated).isEqualTo(1);
        assertThat(overdueCandidate.getStatus()).isEqualTo(BillStatus.OVERDUE);
        assertThat(overdueCandidate.getPenaltyAmount()).isEqualByComparingTo("1091.50");
        assertThat(overdueCandidate.getOutstandingBalance())
                .isEqualByComparingTo(originalOutstanding.add(BigDecimal.valueOf(1091.50)));
        verify(notificationService).notifyBillOverdue(overdueCandidate);
    }

    @Test
    void getBillById_verifiesCustomerAccess() {
        when(billRepository.findById(50L)).thenReturn(Optional.of(bill));
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);

        billService.getBillById(50L);

        verify(customerAccessGuard).verifyCustomerOwnership(10L);
    }
}
