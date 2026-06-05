package rapha.dev.java_app.support;

import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.entity.Payment;
import rapha.dev.java_app.domain.entity.Role;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.entity.TariffTier;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.domain.enums.MeterStatus;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.NotificationStatus;
import rapha.dev.java_app.domain.enums.NotificationType;
import rapha.dev.java_app.domain.enums.PaymentMethod;
import rapha.dev.java_app.domain.enums.PaymentStatus;
import rapha.dev.java_app.domain.enums.RoleName;
import rapha.dev.java_app.domain.enums.TariffType;
import rapha.dev.java_app.domain.enums.UserStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static Role adminRole() {
        return Role.builder().id(1L).name(RoleName.ROLE_ADMIN).description("Admin").build();
    }

    public static Role customerRole() {
        return Role.builder().id(4L).name(RoleName.ROLE_CUSTOMER).description("Customer").build();
    }

    public static Role financeRole() {
        return Role.builder().id(3L).name(RoleName.ROLE_FINANCE).description("Finance").build();
    }

    public static Role operatorRole() {
        return Role.builder().id(2L).name(RoleName.ROLE_OPERATOR).description("Operator").build();
    }

    public static User adminUser() {
        return User.builder()
                .id(1L)
                .firstName("Admin")
                .lastName("User")
                .email("admin@test.wasac.rw")
                .phoneNumber("+250780000001")
                .passwordHash("encoded")
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .mustChangePassword(false)
                .roles(Set.of(adminRole()))
                .build();
    }

    public static User customerUser() {
        return User.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Customer")
                .email("customer@test.wasac.rw")
                .phoneNumber("+250780000002")
                .passwordHash("encoded")
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .mustChangePassword(false)
                .roles(Set.of(customerRole()))
                .build();
    }

    public static Customer activeCustomer() {
        return Customer.builder()
                .id(10L)
                .fullName("Jane Customer")
                .nationalId("1199887766554433")
                .email("customer@test.wasac.rw")
                .phoneNumber("+250780000002")
                .address("Kigali, Rwanda")
                .status(CustomerStatus.ACTIVE)
                .user(customerUser())
                .build();
    }

    public static Meter activeMeter(Customer customer) {
        return Meter.builder()
                .id(20L)
                .meterNumber("WM-10001")
                .meterType(MeterType.WATER)
                .installationDate(LocalDate.of(2024, 1, 15))
                .status(MeterStatus.ACTIVE)
                .customer(customer)
                .build();
    }

    public static MeterReading sampleReading(Meter meter, User operator) {
        return MeterReading.builder()
                .id(30L)
                .meter(meter)
                .capturedBy(operator)
                .previousReading(BigDecimal.valueOf(100))
                .currentReading(BigDecimal.valueOf(150))
                .readingDate(LocalDate.of(2025, 6, 1))
                .readingMonth(6)
                .readingYear(2025)
                .build();
    }

    public static Tariff flatWaterTariff() {
        return Tariff.builder()
                .id(40L)
                .tariffName("Water Flat v1")
                .meterType(MeterType.WATER)
                .tariffType(TariffType.FLAT_RATE)
                .fixedCharge(BigDecimal.valueOf(500))
                .vatPercentage(BigDecimal.valueOf(18))
                .penaltyPercentage(BigDecimal.valueOf(5))
                .flatRatePerUnit(BigDecimal.valueOf(350))
                .versionNo(1)
                .effectiveFrom(LocalDate.of(2025, 1, 1))
                .active(true)
                .tiers(new ArrayList<>())
                .build();
    }

    public static Tariff tierElectricityTariff() {
        Tariff tariff = Tariff.builder()
                .id(41L)
                .tariffName("Electricity Tier v1")
                .meterType(MeterType.ELECTRICITY)
                .tariffType(TariffType.TIER_BASED)
                .fixedCharge(BigDecimal.valueOf(1000))
                .vatPercentage(BigDecimal.valueOf(18))
                .penaltyPercentage(BigDecimal.valueOf(5))
                .versionNo(1)
                .effectiveFrom(LocalDate.of(2025, 1, 1))
                .active(true)
                .tiers(new ArrayList<>())
                .build();

        List<TariffTier> tiers = List.of(
                TariffTier.builder().tariff(tariff).minUnit(BigDecimal.ZERO).maxUnit(BigDecimal.valueOf(50))
                        .ratePerUnit(BigDecimal.valueOf(120)).build(),
                TariffTier.builder().tariff(tariff).minUnit(BigDecimal.valueOf(50)).maxUnit(null)
                        .ratePerUnit(BigDecimal.valueOf(180)).build()
        );
        tariff.getTiers().addAll(tiers);
        return tariff;
    }

    public static Bill pendingBill(Customer customer, Meter meter, MeterReading reading, Tariff tariff) {
        return Bill.builder()
                .id(50L)
                .billReference("BILL-2025-TESTREF1")
                .customer(customer)
                .meter(meter)
                .reading(reading)
                .tariff(tariff)
                .billingMonth(6)
                .billingYear(2025)
                .unitsConsumed(BigDecimal.valueOf(50))
                .fixedCharge(BigDecimal.valueOf(500))
                .taxAmount(BigDecimal.valueOf(3330))
                .penaltyAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.valueOf(21830))
                .outstandingBalance(BigDecimal.valueOf(21830))
                .status(BillStatus.PENDING)
                .dueDate(LocalDate.now().plusDays(30))
                .generatedDate(LocalDate.now())
                .build();
    }

    public static Bill approvedBill(Customer customer, Meter meter, MeterReading reading, Tariff tariff) {
        Bill bill = pendingBill(customer, meter, reading, tariff);
        bill.setStatus(BillStatus.APPROVED);
        bill.setDueDate(LocalDate.now().minusDays(1));
        return bill;
    }

    public static Payment samplePayment(Bill bill) {
        return Payment.builder()
                .id(60L)
                .bill(bill)
                .amountPaid(BigDecimal.valueOf(10000))
                .paymentMethod(PaymentMethod.MOBILE_MONEY)
                .paymentDate(LocalDate.now())
                .paymentStatus(PaymentStatus.APPROVED)
                .transactionReference("TXN-001")
                .build();
    }

    public static Notification sampleNotification(Customer customer, Bill bill) {
        return Notification.builder()
                .id(70L)
                .customer(customer)
                .bill(bill)
                .subject("Bill Generated")
                .message("Your bill is ready")
                .notificationType(NotificationType.BILL_GENERATED)
                .status(NotificationStatus.SENT)
                .sentAt(Instant.now())
                .build();
    }
}
