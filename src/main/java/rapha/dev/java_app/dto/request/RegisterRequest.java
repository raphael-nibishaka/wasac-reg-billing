package rapha.dev.java_app.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rapha.dev.java_app.validation.ValidationPatterns;

@Schema(
        description = "Customer self-registration request. Always creates ROLE_CUSTOMER.",
        example = """
                {
                  "firstName": "Jean",
                  "lastName": "Uwimana",
                  "email": "jean.uwimana@email.com",
                  "phoneNumber": "+250788123456",
                  "password": "SecurePass1"
                }
                """
)
public record RegisterRequest(
        @Schema(example = "Jean") @NotBlank @Size(max = 100) @Pattern(regexp = ValidationPatterns.PERSON_NAME) String firstName,
        @Schema(example = "Uwimana") @NotBlank @Size(max = 100) @Pattern(regexp = ValidationPatterns.PERSON_NAME) String lastName,
        @Schema(example = "jean.uwimana@email.com") @NotBlank @Email @Size(max = 150) String email,
        @Schema(example = "+250788123456") @NotBlank @Size(max = 20) @Pattern(regexp = ValidationPatterns.PHONE_NUMBER) String phoneNumber,
        @Schema(example = "SecurePass1") @NotBlank @Size(min = 8, max = 100) @Pattern(regexp = ValidationPatterns.PASSWORD) String password
) {
}
