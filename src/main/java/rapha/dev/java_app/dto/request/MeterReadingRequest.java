package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Meter reading capture request")
public record MeterReadingRequest(
        @NotNull Long meterId,
        @NotNull @DecimalMin("0.0") BigDecimal currentReading,
        @NotNull LocalDate readingDate
) {
}
