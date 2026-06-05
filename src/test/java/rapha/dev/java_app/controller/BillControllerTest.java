package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.dto.response.MessageResponse;
import rapha.dev.java_app.service.BillService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillControllerTest {

    @Mock
    private BillService billService;

    @InjectMocks
    private BillController billController;

    @Test
    void getAllBills() {
        when(billService.getAllBills()).thenReturn(List.of(sampleBillResponse()));

        assertThat(billController.getAllBills()).hasSize(1);
    }

    @Test
    void getOverdueBills() {
        when(billService.getOverdueBills()).thenReturn(List.of(sampleBillResponse()));

        assertThat(billController.getOverdueBills().getFirst().status()).isEqualTo(BillStatus.OVERDUE);
    }

    @Test
    void markOverdueBills() {
        when(billService.markOverdueBills()).thenReturn(3);

        MessageResponse response = billController.markOverdueBills();

        assertThat(response.message()).isEqualTo("3 bill(s) marked as overdue");
    }

    @Test
    void cancelBill() {
        billController.cancelBill(50L);

        verify(billService).cancelBill(50L);
    }

    private BillResponse sampleBillResponse() {
        return new BillResponse(
                50L, "BILL-2025-TESTREF1", 10L, "Jane Customer", 20L, "WM-10001",
                30L, 40L, 1, 6, 2025, BigDecimal.valueOf(50), BigDecimal.valueOf(500),
                BigDecimal.valueOf(3330), BigDecimal.ZERO, BigDecimal.valueOf(21830),
                BigDecimal.valueOf(21830), BillStatus.OVERDUE,
                LocalDate.now().plusDays(10), LocalDate.now()
        );
    }
}
