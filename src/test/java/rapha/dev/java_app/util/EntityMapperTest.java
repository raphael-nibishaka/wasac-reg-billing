package rapha.dev.java_app.util;

import org.junit.jupiter.api.Test;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.entity.Payment;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.dto.response.CustomerResponse;
import rapha.dev.java_app.dto.response.NotificationResponse;
import rapha.dev.java_app.dto.response.PaymentResponse;
import rapha.dev.java_app.dto.response.UserResponse;
import rapha.dev.java_app.support.TestFixtures;

import static org.assertj.core.api.Assertions.assertThat;

class EntityMapperTest {

    @Test
    void toUserResponse() {
        UserResponse response = EntityMapper.toUserResponse(TestFixtures.adminUser());

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.roles()).contains("ROLE_ADMIN");
    }

    @Test
    void toCustomerResponse() {
        CustomerResponse response = EntityMapper.toCustomerResponse(TestFixtures.activeCustomer());

        assertThat(response.fullName()).isEqualTo("Jane Customer");
        assertThat(response.userId()).isEqualTo(2L);
    }

    @Test
    void toBillResponse() {
        Customer customer = TestFixtures.activeCustomer();
        Meter meter = TestFixtures.activeMeter(customer);
        MeterReading reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        Tariff tariff = TestFixtures.flatWaterTariff();
        Bill bill = TestFixtures.pendingBill(customer, meter, reading, tariff);

        BillResponse response = EntityMapper.toBillResponse(bill);

        assertThat(response.billReference()).isEqualTo("BILL-2025-TESTREF1");
        assertThat(response.customerName()).isEqualTo("Jane Customer");
    }

    @Test
    void toPaymentResponse() {
        Customer customer = TestFixtures.activeCustomer();
        Meter meter = TestFixtures.activeMeter(customer);
        MeterReading reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        Tariff tariff = TestFixtures.flatWaterTariff();
        Bill bill = TestFixtures.pendingBill(customer, meter, reading, tariff);
        Payment payment = TestFixtures.samplePayment(bill);

        PaymentResponse response = EntityMapper.toPaymentResponse(payment);

        assertThat(response.billReference()).isEqualTo(bill.getBillReference());
        assertThat(response.transactionReference()).isEqualTo("TXN-001");
    }

    @Test
    void toNotificationResponse() {
        Customer customer = TestFixtures.activeCustomer();
        Meter meter = TestFixtures.activeMeter(customer);
        MeterReading reading = TestFixtures.sampleReading(meter, TestFixtures.adminUser());
        Tariff tariff = TestFixtures.flatWaterTariff();
        Bill bill = TestFixtures.pendingBill(customer, meter, reading, tariff);
        Notification notification = TestFixtures.sampleNotification(customer, bill);

        NotificationResponse response = EntityMapper.toNotificationResponse(notification);

        assertThat(response.subject()).isEqualTo("Bill Generated");
        assertThat(response.customerId()).isEqualTo(10L);
    }
}
