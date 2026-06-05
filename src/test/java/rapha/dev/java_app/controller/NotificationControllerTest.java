package rapha.dev.java_app.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.enums.NotificationStatus;
import rapha.dev.java_app.domain.enums.NotificationType;
import rapha.dev.java_app.dto.response.NotificationResponse;
import rapha.dev.java_app.service.NotificationService;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationController notificationController;

    @Test
    void getNotificationsByCustomer() {
        when(notificationService.getNotificationsByCustomer(10L)).thenReturn(List.of(
                new NotificationResponse(70L, 10L, 50L, "Bill Generated", "Your bill is ready",
                        NotificationType.BILL_GENERATED, NotificationStatus.SENT, Instant.now())
        ));

        assertThat(notificationController.getNotificationsByCustomer(10L)).hasSize(1);
    }
}
