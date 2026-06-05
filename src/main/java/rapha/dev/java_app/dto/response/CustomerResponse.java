package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.CustomerStatus;

public record CustomerResponse(
        Long id,
        String fullName,
        String nationalId,
        String email,
        String phoneNumber,
        String address,
        CustomerStatus status,
        Long userId
) {
}
