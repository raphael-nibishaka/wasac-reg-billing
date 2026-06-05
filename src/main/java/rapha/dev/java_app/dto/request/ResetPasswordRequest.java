package rapha.dev.java_app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.validation.ValidationPatterns;

public record ResetPasswordRequest(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = ValidationPatterns.OTP, message = "OTP must be a 6-digit code") String otp,
        @NotBlank @Size(min = 8, max = 100) @Pattern(regexp = ValidationPatterns.PASSWORD) String newPassword
) {
}
