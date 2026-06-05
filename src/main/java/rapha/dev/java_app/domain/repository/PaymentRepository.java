package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rapha.dev.java_app.domain.entity.Payment;

import java.time.LocalDate;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBillIdOrderByPaymentDateDesc(Long billId);

    List<Payment> findByBillCustomerIdOrderByPaymentDateDesc(Long customerId);

    List<Payment> findAllByOrderByPaymentDateDesc();

    long countByPaymentDate(LocalDate paymentDate);
}
