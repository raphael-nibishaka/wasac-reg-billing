package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.validation.ValidationPatterns;
import rapha.dev.java_app.domain.enums.MeterType;

import java.time.LocalDate;

@Schema(description = "Meter create/update request")
public record MeterRequest(
        @NotBlank @Size(max = 50) @Pattern(regexp = ValidationPatterns.METER_NUMBER) String meterNumber,
        @NotNull MeterType meterType,
        @NotNull LocalDate installationDate,
        MeterStatus status,
        @NotNull Long customerId
) {
}
