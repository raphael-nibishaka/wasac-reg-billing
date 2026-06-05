package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.entity.MeterReading;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.CustomerStatus;
import rapha.dev.java_app.domain.repository.BillRepository;
import rapha.dev.java_app.domain.repository.MeterReadingRepository;
import rapha.dev.java_app.dto.request.GenerateBillRequest;
import rapha.dev.java_app.dto.response.BillResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.util.BillingFormatUtils;
import rapha.dev.java_app.util.EntityMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final TariffService tariffService;
    private final BillingCalculator billingCalculator;
    private final CustomerAccessGuard customerAccessGuard;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Transactional
    public BillResponse generateBill(GenerateBillRequest request) {
        MeterReading reading = meterReadingRepository.findById(request.readingId())
                .orElseThrow(() -> new ResourceNotFoundException("Meter reading not found: " + request.readingId()));

        if (billRepository.existsByReadingId(reading.getId())) {
            throw new BusinessRuleException("Bill already exists for this reading");
        }

        Meter meter = reading.getMeter();
        Customer customer = meter.getCustomer();

        if (customer.getStatus() != CustomerStatus.ACTIVE) {
            throw new BusinessRuleException("Inactive customers cannot receive bills");
        }

        Tariff tariff = tariffService.findActiveTariffForBilling(meter.getMeterType(), reading.getReadingDate());
        BigDecimal unitsConsumed = reading.getCurrentReading().subtract(reading.getPreviousReading());
        BigDecimal consumptionCharge = billingCalculator.calculateConsumptionCharge(tariff, unitsConsumed);
        BigDecimal subtotal = consumptionCharge.add(tariff.getFixedCharge());
        BigDecimal taxAmount = billingCalculator.calculateTax(subtotal, tariff.getVatPercentage());
        BigDecimal totalAmount = subtotal.add(taxAmount);

        int dueDays = request.dueDays() != null ? request.dueDays() : 30;
        LocalDate generatedDate = LocalDate.now();

        Bill bill = Bill.builder()
                .billReference(generateBillReference())
                .customer(customer)
                .meter(meter)
                .reading(reading)
                .tariff(tariff)
                .billingMonth(reading.getReadingMonth())
                .billingYear(reading.getReadingYear())
                .unitsConsumed(unitsConsumed)
                .fixedCharge(tariff.getFixedCharge())
                .taxAmount(taxAmount)
                .penaltyAmount(BigDecimal.ZERO)
                .totalAmount(totalAmount)
                .outstandingBalance(totalAmount)
                .status(BillStatus.PENDING)
                .dueDate(generatedDate.plusDays(dueDays))
                .generatedDate(generatedDate)
                .build();

        Bill saved = billRepository.save(bill);
        emailService.sendBillGeneratedEmail(
                customer.getEmail(),
                customer.getFullName(),
                BillingFormatUtils.billingPeriod(saved.getBillingMonth(), saved.getBillingYear()),
                BillingFormatUtils.formatFrw(saved.getTotalAmount()),
                saved.getBillReference()
        );
        return EntityMapper.toBillResponse(saved);
    }

    @Transactional
    public BillResponse approveBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));

        if (bill.getStatus() != BillStatus.PENDING) {
            throw new BusinessRuleException("Only pending bills can be approved");
        }

        bill.setStatus(BillStatus.APPROVED);
        return EntityMapper.toBillResponse(billRepository.save(bill));
    }

    @Transactional(readOnly = true)
    public BillResponse getBillById(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + id));
        customerAccessGuard.verifyCustomerOwnership(bill.getCustomer().getId());
        return EntityMapper.toBillResponse(bill);
    }

    @Transactional(readOnly = true)
    public BillResponse getBillByReference(String reference) {
        Bill bill = billRepository.findByBillReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + reference));
        customerAccessGuard.verifyCustomerOwnership(bill.getCustomer().getId());
        return EntityMapper.toBillResponse(bill);
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBillsByCustomer(Long customerId) {
        customerAccessGuard.verifyCustomerOwnership(customerId);
        return billRepository.findByCustomerIdOrderByGeneratedDateDesc(customerId).stream()
                .map(EntityMapper::toBillResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAllBills() {
        return billRepository.findAll().stream()
                .map(EntityMapper::toBillResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getBillsByStatus(BillStatus status) {
        return billRepository.findByStatusOrderByGeneratedDateDesc(status).stream()
                .map(EntityMapper::toBillResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getOverdueBills() {
        return billRepository.findByStatusOrderByGeneratedDateDesc(BillStatus.OVERDUE).stream()
                .map(EntityMapper::toBillResponse)
                .toList();
    }

    @Transactional
    public int markOverdueBills() {
        LocalDate today = LocalDate.now();
        List<Bill> overdueCandidates = billRepository
                .findByStatusAndDueDateBeforeOrderByDueDateAsc(BillStatus.APPROVED, today);

        for (Bill bill : overdueCandidates) {
            applyOverduePenalty(bill);
            bill.setStatus(BillStatus.OVERDUE);
            billRepository.save(bill);
            notificationService.notifyBillOverdue(bill);
        }

        return overdueCandidates.size();
    }

    private void applyOverduePenalty(Bill bill) {
        if (bill.getPenaltyAmount() != null && bill.getPenaltyAmount().compareTo(BigDecimal.ZERO) > 0) {
            return;
        }

        Tariff tariff = bill.getTariff();
        BigDecimal penalty = billingCalculator.calculatePenalty(
                bill.getOutstandingBalance(),
                tariff.getPenaltyPercentage()
        );

        if (penalty.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        bill.setPenaltyAmount(penalty);
        bill.setTotalAmount(bill.getTotalAmount().add(penalty));
        bill.setOutstandingBalance(bill.getOutstandingBalance().add(penalty));
    }

    @Transactional
    public void cancelBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));

        if (bill.getStatus() != BillStatus.PENDING) {
            throw new BusinessRuleException("Only pending bills can be cancelled");
        }

        billRepository.delete(bill);
    }

    private String generateBillReference() {
        return "BILL-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
