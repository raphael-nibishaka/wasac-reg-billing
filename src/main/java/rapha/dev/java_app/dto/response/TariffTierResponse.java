package rapha.dev.java_app.dto.response;

import java.math.BigDecimal;

public record TariffTierResponse(
        Long id,
        BigDecimal minUnit,
        BigDecimal maxUnit,
        BigDecimal ratePerUnit
) {
}
