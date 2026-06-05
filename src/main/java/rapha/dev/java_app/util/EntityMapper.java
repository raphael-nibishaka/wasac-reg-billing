package rapha.dev.java_app.util;

import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Notification;
import rapha.dev.java_app.domain.entity.Payment;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.entity.TariffTier;
import rapha.dev.java_app.domain.entity.User;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.dto.response.CustomerResponse;
import rapha.dev.java_app.dto.response.MeterReadingResponse;
import rapha.dev.java_app.dto.response.MeterResponse;
import rapha.dev.java_app.dto.response.NotificationResponse;
import rapha.dev.java_app.dto.response.PaymentResponse;
import rapha.dev.java_app.dto.response.TariffResponse;
import rapha.dev.java_app.dto.response.TariffTierResponse;
import rapha.dev.java_app.dto.response.UserResponse;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus(),
                user.getRoles().stream().map(role -> role.getName().name()).toList(),
                user.getCreatedAt()
        );
    }

    public static CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getNationalId(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getStatus(),
                customer.getUser() != null ? customer.getUser().getId() : null
        );
    }

    public static MeterResponse toMeterResponse(Meter meter) {
        return new MeterResponse(
                meter.getId(),
                meter.getMeterNumber(),
                meter.getMeterType(),
                meter.getInstallationDate(),
                meter.getStatus(),
                meter.getCustomer().getId(),
                meter.getCustomer().getFullName()
        );
    }

    public static MeterReadingResponse toMeterReadingResponse(MeterReading reading) {
        return new MeterReadingResponse(
                reading.getId(),
                reading.getMeter().getId(),
                reading.getMeter().getMeterNumber(),
                reading.getCapturedBy().getId(),
                reading.getCapturedBy().getFirstName() + " " + reading.getCapturedBy().getLastName(),
                reading.getPreviousReading(),
                reading.getCurrentReading(),
                reading.getReadingDate(),
                reading.getReadingMonth(),
                reading.getReadingYear()
        );
    }

    public static TariffTierResponse toTariffTierResponse(TariffTier tier) {
        return new TariffTierResponse(
                tier.getId(),
                tier.getMinUnit(),
                tier.getMaxUnit(),
                tier.getRatePerUnit()
        );
    }

    public static TariffResponse toTariffResponse(Tariff tariff) {
        return new TariffResponse(
                tariff.getId(),
                tariff.getTariffName(),
                tariff.getMeterType(),
                tariff.getTariffType(),
                tariff.getFixedCharge(),
                tariff.getVatPercentage(),
                tariff.getPenaltyPercentage(),
                tariff.getFlatRatePerUnit(),
                tariff.getVersionNo(),
                tariff.getEffectiveFrom(),
                tariff.getEffectiveTo(),
                tariff.getActive(),
                tariff.getTiers().stream().map(EntityMapper::toTariffTierResponse).toList()
        );
    }

    public static BillResponse toBillResponse(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getBillReference(),
                bill.getCustomer().getId(),
                bill.getCustomer().getFullName(),
                bill.getMeter().getId(),
                bill.getMeter().getMeterNumber(),
                bill.getReading().getId(),
                bill.getTariff().getId(),
                bill.getTariff().getVersionNo(),
                bill.getBillingMonth(),
                bill.getBillingYear(),
                bill.getUnitsConsumed(),
                bill.getFixedCharge(),
                bill.getTaxAmount(),
                bill.getPenaltyAmount(),
                bill.getTotalAmount(),
                bill.getOutstandingBalance(),
                bill.getStatus(),
                bill.getDueDate(),
                bill.getGeneratedDate()
        );
    }

    public static PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBill().getId(),
                payment.getBill().getBillReference(),
                payment.getAmountPaid(),
                payment.getPaymentMethod(),
                payment.getPaymentDate(),
                payment.getPaymentStatus(),
                payment.getTransactionReference()
        );
    }

    public static NotificationResponse toNotificationResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getCustomer().getId(),
                notification.getBill() != null ? notification.getBill().getId() : null,
                notification.getSubject(),
                notification.getMessage(),
                notification.getNotificationType(),
                notification.getStatus(),
                notification.getSentAt()
        );
    }
}
