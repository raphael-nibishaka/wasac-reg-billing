package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.PaymentMethod;
import rapha.dev.java_app.domain.enums.PaymentStatus;
import rapha.dev.java_app.dto.response.PaymentResponse;
import rapha.dev.java_app.service.PaymentService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    @Test
    void getAllPayments() {
        when(paymentService.getAllPayments()).thenReturn(List.of(
                new PaymentResponse(60L, 50L, "BILL-2025-TESTREF1", BigDecimal.valueOf(10000),
                        PaymentMethod.MOBILE_MONEY, LocalDate.now(), PaymentStatus.APPROVED, "TXN-001")
        ));

        assertThat(paymentController.getAllPayments().getFirst().transactionReference()).isEqualTo("TXN-001");
    }
}
