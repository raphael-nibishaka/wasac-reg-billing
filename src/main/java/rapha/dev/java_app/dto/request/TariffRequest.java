package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.TariffType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Tariff configuration request")
public record TariffRequest(
        @NotBlank @Size(max = 150) String tariffName,
        @NotNull MeterType meterType,
        @NotNull TariffType tariffType,
        @NotNull @DecimalMin("0.0") BigDecimal fixedCharge,
        @NotNull @DecimalMin("0.0") BigDecimal vatPercentage,
        @NotNull @DecimalMin("0.0") BigDecimal penaltyPercentage,
        BigDecimal flatRatePerUnit,
        @NotNull LocalDate effectiveFrom,
        List<TariffTierRequest> tiers
) {
}
