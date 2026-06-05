package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.PaymentMethod;
import rapha.dev.java_app.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentResponse(
        Long id,
        Long billId,
        String billReference,
        BigDecimal amountPaid,
        PaymentMethod paymentMethod,
        LocalDate paymentDate,
        PaymentStatus paymentStatus,
        String transactionReference
) {
}
