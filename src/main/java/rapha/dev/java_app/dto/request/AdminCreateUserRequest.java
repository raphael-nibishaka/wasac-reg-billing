package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.validation.ValidationPatterns;
import rapha.dev.java_app.domain.enums.UserStatus;

@Schema(description = "Admin-only user creation. Password is optional — a temporary password is generated and emailed.")
public record AdminCreateUserRequest(
        @NotBlank @Size(max = 100) @Pattern(regexp = ValidationPatterns.PERSON_NAME) String firstName,
        @NotBlank @Size(max = 100) @Pattern(regexp = ValidationPatterns.PERSON_NAME) String lastName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 20) @Pattern(regexp = ValidationPatterns.PHONE_NUMBER) String phoneNumber,
        @Size(min = 8, max = 100) @Pattern(regexp = ValidationPatterns.PASSWORD) String password,
        @NotNull RoleName role,
        UserStatus status
) {
}
