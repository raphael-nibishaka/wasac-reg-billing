package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.validation.ValidationPatterns;

@Schema(description = "Customer self-onboarding after registration")
public record CustomerOnboardRequest(
        @NotBlank @Size(max = 200) @Pattern(regexp = ValidationPatterns.PERSON_NAME) String fullName,
        @NotBlank @Size(min = 16, max = 16) @Pattern(regexp = ValidationPatterns.NATIONAL_ID, message = "National ID must be exactly 16 digits") String nationalId,
        @NotBlank @Size(max = 500) @Pattern(regexp = ValidationPatterns.SAFE_ADDRESS) String address
) {
}
