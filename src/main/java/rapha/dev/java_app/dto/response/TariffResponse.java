package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.TariffType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TariffResponse(
        Long id,
        String tariffName,
        MeterType meterType,
        TariffType tariffType,
        BigDecimal fixedCharge,
        BigDecimal vatPercentage,
        BigDecimal penaltyPercentage,
        BigDecimal flatRatePerUnit,
        Integer versionNo,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        Boolean active,
        List<TariffTierResponse> tiers
) {
}
