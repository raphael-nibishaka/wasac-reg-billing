package rapha.dev.java_app.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Authentication response with access and refresh tokens")
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        Long userId,
        String email,
        String firstName,
        String lastName,
        List<String> roles,
        boolean requiresEmailVerification,
        boolean requiresPasswordChange,
        String message
) {
    public static AuthResponse pendingEmailVerification(String email, String message) {
        return new AuthResponse(null, null, null, null, null, email, null, null, null, true, false, message);
    }

    public static AuthResponse pendingPasswordChange(String email, String firstName, String lastName, String message) {
        return new AuthResponse(null, null, null, null, null, email, firstName, lastName, null, false, true, message);
    }
}
