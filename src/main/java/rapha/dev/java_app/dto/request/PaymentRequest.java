package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.domain.enums.PaymentMethod;
import rapha.dev.java_app.validation.ValidationPatterns;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Payment recording request")
public record PaymentRequest(
        @NotBlank @Size(max = 50) String billReference,
        @NotNull @DecimalMin("0.01") BigDecimal amountPaid,
        @NotNull PaymentMethod paymentMethod,
        @NotNull LocalDate paymentDate,
        @Size(max = 100) @Pattern(regexp = ValidationPatterns.TRANSACTION_REFERENCE) String transactionReference
) {
}
