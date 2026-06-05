package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.enums.MeterType;

import java.time.LocalDate;

public record MeterResponse(
        Long id,
        String meterNumber,
        MeterType meterType,
        LocalDate installationDate,
        MeterStatus status,
        Long customerId,
        String customerName
) {
}
