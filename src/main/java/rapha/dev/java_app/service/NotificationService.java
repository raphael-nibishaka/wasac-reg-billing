package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.repository.NotificationRepository;
import rapha.dev.java_app.dto.response.NotificationResponse;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.util.EntityMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CustomerAccessGuard customerAccessGuard;

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByCustomer(Long customerId) {
        customerAccessGuard.verifyCustomerOwnership(customerId);
        return notificationRepository.findByCustomerIdOrderBySentAtDesc(customerId).stream()
                .map(EntityMapper::toNotificationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + id));
        customerAccessGuard.verifyCustomerOwnership(notification.getCustomer().getId());
        return EntityMapper.toNotificationResponse(notification);
    }
}
