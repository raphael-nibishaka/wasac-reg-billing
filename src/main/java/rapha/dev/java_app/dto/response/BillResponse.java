package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.BillStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        String billReference,
        Long customerId,
        String customerName,
        Long meterId,
        String meterNumber,
        Long readingId,
        Long tariffId,
        Integer tariffVersion,
        Integer billingMonth,
        Integer billingYear,
        BigDecimal unitsConsumed,
        BigDecimal fixedCharge,
        BigDecimal taxAmount,
        BigDecimal penaltyAmount,
        BigDecimal totalAmount,
        BigDecimal outstandingBalance,
        BillStatus status,
        LocalDate dueDate,
        LocalDate generatedDate
) {
}
