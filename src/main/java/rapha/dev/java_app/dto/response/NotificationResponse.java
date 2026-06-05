package rapha.dev.java_app.dto.response;

import rapha.dev.java_app.domain.enums.NotificationStatus;
import rapha.dev.java_app.domain.enums.NotificationType;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        Long customerId,
        Long billId,
        String subject,
        String message,
        NotificationType notificationType,
        NotificationStatus status,
        Instant sentAt
) {
}
