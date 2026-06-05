package rapha.dev.java_app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.validation.ValidationPatterns;

public record ChangePasswordRequest(
        @NotBlank @Size(min = 8, max = 100) String currentPassword,
        @NotBlank @Size(min = 8, max = 100) @Pattern(regexp = ValidationPatterns.PASSWORD) String newPassword
) {
}
