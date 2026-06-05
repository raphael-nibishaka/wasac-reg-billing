package rapha.dev.java_app.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeterReadingResponse(
        Long id,
        Long meterId,
        String meterNumber,
        Long capturedById,
        String capturedByName,
        BigDecimal previousReading,
        BigDecimal currentReading,
        LocalDate readingDate,
        Integer readingMonth,
        Integer readingYear
) {
}
