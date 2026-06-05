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
import rapha.dev.java_app.domain.entity.Payment;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.PaymentMethod;
import rapha.dev.java_app.domain.repository.BillRepository;
import rapha.dev.java_app.domain.repository.PaymentRepository;
import rapha.dev.java_app.dto.request.PaymentRequest;
import rapha.dev.java_app.dto.response.PaymentResponse;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BillRepository billRepository;
    @Mock
    private CustomerAccessGuard customerAccessGuard;

    @InjectMocks
    private PaymentService paymentService;

    private Bill bill;

    @BeforeEach
    void setUp() {
        Customer customer = TestFixtures.activeCustomer();
        Meter meter = TestFixtures.activeMeter(customer);
        MeterReading reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        Tariff tariff = TestFixtures.flatWaterTariff();
        bill = TestFixtures.pendingBill(customer, meter, reading, tariff);
        bill.setStatus(BillStatus.APPROVED);
    }

    @Test
    void recordPayment_success() {
        when(billRepository.findByBillReference(bill.getBillReference())).thenReturn(Optional.of(bill));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(60L);
            return payment;
        });

        PaymentRequest request = new PaymentRequest(
                bill.getBillReference(),
                BigDecimal.valueOf(10000),
                PaymentMethod.MOBILE_MONEY,
                LocalDate.now(),
                "TXN-001"
        );

        PaymentResponse response = paymentService.recordPayment(request);

        assertThat(response.amountPaid()).isEqualByComparingTo("10000");
        verify(billRepository).flush();
    }

    @Test
    void recordPayment_billNotFound() {
        when(billRepository.findByBillReference("UNKNOWN")).thenReturn(Optional.empty());

        PaymentRequest request = new PaymentRequest(
                "UNKNOWN", BigDecimal.TEN, PaymentMethod.CASH, LocalDate.now(), null
        );

        assertThatThrownBy(() -> paymentService.recordPayment(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void recordPayment_pendingBillRejected() {
        bill.setStatus(BillStatus.PENDING);
        when(billRepository.findByBillReference(bill.getBillReference())).thenReturn(Optional.of(bill));

        PaymentRequest request = new PaymentRequest(
                bill.getBillReference(), BigDecimal.TEN, PaymentMethod.CASH, LocalDate.now(), null
        );

        assertThatThrownBy(() -> paymentService.recordPayment(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("approved");
    }

    @Test
    void recordPayment_exceedsOutstanding() {
        when(billRepository.findByBillReference(bill.getBillReference())).thenReturn(Optional.of(bill));

        PaymentRequest request = new PaymentRequest(
                bill.getBillReference(),
                bill.getOutstandingBalance().add(BigDecimal.ONE),
                PaymentMethod.CASH,
                LocalDate.now(),
                null
        );

        assertThatThrownBy(() -> paymentService.recordPayment(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exceed outstanding");
    }

    @Test
    void getPaymentById_verifiesOwnership() {
        Payment payment = TestFixtures.samplePayment(bill);
        when(paymentRepository.findById(60L)).thenReturn(Optional.of(payment));
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);

        paymentService.getPaymentById(60L);

        verify(customerAccessGuard).verifyCustomerOwnership(10L);
    }

    @Test
    void getAllPayments() {
        when(paymentRepository.findAllByOrderByPaymentDateDesc())
                .thenReturn(List.of(TestFixtures.samplePayment(bill)));

        assertThat(paymentService.getAllPayments()).hasSize(1);
    }
}
