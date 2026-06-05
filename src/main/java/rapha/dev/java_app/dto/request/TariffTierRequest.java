package rapha.dev.java_app.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TariffTierRequest(
        @NotNull @DecimalMin("0.0") BigDecimal minUnit,
        BigDecimal maxUnit,
        @NotNull @DecimalMin("0.0") BigDecimal ratePerUnit
) {
}
