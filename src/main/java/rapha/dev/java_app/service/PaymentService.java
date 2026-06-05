package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.entity.Payment;
import rapha.dev.java_app.domain.enums.BillStatus;
import rapha.dev.java_app.domain.enums.PaymentStatus;
import rapha.dev.java_app.domain.repository.BillRepository;
import rapha.dev.java_app.domain.repository.PaymentRepository;
import rapha.dev.java_app.dto.request.PaymentRequest;
import rapha.dev.java_app.dto.response.PaymentResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.security.CustomerAccessGuard;
import rapha.dev.java_app.util.BillingFormatUtils;
import rapha.dev.java_app.util.EntityMapper;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;
    private final CustomerAccessGuard customerAccessGuard;
    private final EmailService emailService;

    /**
     * Persists an approved payment. Outstanding balance, bill status, and customer
     * notifications are applied by PostgreSQL routines in {@code V2__routines.sql}.
     */
    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request) {
        Bill bill = billRepository.findByBillReference(request.billReference())
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + request.billReference()));

        if (bill.getStatus() == BillStatus.PAID) {
            throw new BusinessRuleException("Bill is already fully paid");
        }

        if (bill.getStatus() == BillStatus.PENDING) {
            throw new BusinessRuleException("Bill must be approved before accepting payments");
        }

        if (request.amountPaid().compareTo(bill.getOutstandingBalance()) > 0) {
            throw new BusinessRuleException("Payment amount cannot exceed outstanding balance");
        }

        Payment payment = Payment.builder()
                .bill(bill)
                .amountPaid(request.amountPaid())
                .paymentMethod(request.paymentMethod())
                .paymentDate(request.paymentDate())
                .paymentStatus(PaymentStatus.APPROVED)
                .transactionReference(request.transactionReference())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        billRepository.flush();

        Bill updatedBill = billRepository.findById(bill.getId()).orElse(bill);
        sendPaymentEmail(updatedBill, savedPayment.getAmountPaid());

        return EntityMapper.toPaymentResponse(savedPayment);
    }

    private void sendPaymentEmail(Bill bill, BigDecimal amountPaid) {
        String customerEmail = bill.getCustomer().getEmail();
        String customerName = bill.getCustomer().getFullName();
        String amountFrw = BillingFormatUtils.formatFrw(amountPaid);

        if (bill.getStatus() == BillStatus.PAID) {
            emailService.sendPaymentCompleteEmail(
                    customerEmail,
                    customerName,
                    BillingFormatUtils.billingPeriod(bill.getBillingMonth(), bill.getBillingYear()),
                    BillingFormatUtils.formatFrw(bill.getTotalAmount())
            );
        } else {
            emailService.sendPaymentReceivedEmail(
                    customerEmail,
                    customerName,
                    amountFrw,
                    bill.getBillReference()
            );
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));
        customerAccessGuard.verifyCustomerOwnership(bill.getCustomer().getId());

        return paymentRepository.findByBillIdOrderByPaymentDateDesc(billId).stream()
                .map(EntityMapper::toPaymentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByCustomer(Long customerId) {
        customerAccessGuard.verifyCustomerOwnership(customerId);
        return paymentRepository.findByBillCustomerIdOrderByPaymentDateDesc(customerId).stream()
                .map(EntityMapper::toPaymentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc().stream()
                .map(EntityMapper::toPaymentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        customerAccessGuard.verifyCustomerOwnership(payment.getBill().getCustomer().getId());
        return EntityMapper.toPaymentResponse(payment);
    }
}
