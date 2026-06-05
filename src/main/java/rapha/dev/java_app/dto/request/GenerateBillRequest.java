package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Bill generation request from a meter reading")
public record GenerateBillRequest(
        @NotNull Long readingId,
        Integer dueDays
) {
}
