package rapha.dev.java_app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.repository.NotificationRepository;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.support.TestFixtures;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private CustomerAccessGuard customerAccessGuard;

    @InjectMocks
    private NotificationService notificationService;

    private Customer customer;
    private Notification notification;

    @BeforeEach
    void setUp() {
        customer = TestFixtures.activeCustomer();
        Meter meter = TestFixtures.activeMeter(customer);
        MeterReading reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        Tariff tariff = TestFixtures.flatWaterTariff();
        Bill bill = TestFixtures.pendingBill(customer, meter, reading, tariff);
        notification = TestFixtures.sampleNotification(customer, bill);
    }

    @Test
    void getNotificationsByCustomer() {
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);
        when(notificationRepository.findByCustomerIdOrderBySentAtDesc(10L)).thenReturn(List.of(notification));

        assertThat(notificationService.getNotificationsByCustomer(10L)).hasSize(1);
        verify(customerAccessGuard).verifyCustomerOwnership(10L);
    }

    @Test
    void getNotificationById_notFound() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.getNotificationById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getNotificationById_success() {
        when(notificationRepository.findById(70L)).thenReturn(Optional.of(notification));
        doNothing().when(customerAccessGuard).verifyCustomerOwnership(10L);

        assertThat(notificationService.getNotificationById(70L).subject()).isEqualTo("Bill Generated");
    }
}
