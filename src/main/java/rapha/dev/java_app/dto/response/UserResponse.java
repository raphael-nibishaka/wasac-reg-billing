package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.UserStatus;

import java.time.Instant;
import java.util.List;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        UserStatus status,
        List<String> roles,
        Instant createdAt
) {
}
