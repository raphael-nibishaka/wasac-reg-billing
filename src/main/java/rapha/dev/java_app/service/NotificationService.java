package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.enums.NotificationStatus;
import rapha.dev.java_app.domain.enums.NotificationType;
import rapha.dev.java_app.domain.repository.NotificationRepository;
import rapha.dev.java_app.dto.response.NotificationResponse;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.util.BillingFormatUtils;
import rapha.dev.java_app.util.EntityMapper;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CustomerAccessGuard customerAccessGuard;
    private final EmailService emailService;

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

    @Transactional
    public void notifyBillOverdue(Bill bill) {
        String customerName = bill.getCustomer().getFullName();
        String message = """
                Dear %s,

                Your utility bill %s was due on %s and remains unpaid. A penalty has been applied where applicable. \
                Outstanding balance: %s FRW.

                Please settle your account promptly.

                — WASAC & REG Utility Billing""".formatted(
                customerName,
                bill.getBillReference(),
                bill.getDueDate(),
                bill.getOutstandingBalance().toPlainString()
        );

        Notification notification = Notification.builder()
                .customer(bill.getCustomer())
                .bill(bill)
                .subject("Bill Overdue")
                .message(message)
                .notificationType(NotificationType.BILL_OVERDUE)
                .status(NotificationStatus.SENT)
                .sentAt(Instant.now())
                .build();

        notificationRepository.save(notification);

        emailService.sendBillOverdueEmail(
                bill.getCustomer().getEmail(),
                customerName,
                bill.getBillReference(),
                bill.getDueDate().toString(),
                BillingFormatUtils.formatFrw(bill.getOutstandingBalance())
        );
    }
}
