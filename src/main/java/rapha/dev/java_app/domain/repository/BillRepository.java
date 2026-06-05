package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rapha.dev.java_app.domain.entity.Bill;
import rapha.dev.java_app.domain.enums.BillStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByBillReference(String billReference);

    boolean existsByReadingId(Long readingId);

    List<Bill> findByCustomerIdOrderByGeneratedDateDesc(Long customerId);

    List<Bill> findByStatusOrderByGeneratedDateDesc(BillStatus status);

    List<Bill> findByStatusAndDueDateBeforeOrderByDueDateAsc(BillStatus status, LocalDate dueDate);

    long countByStatus(BillStatus status);

    @Query("SELECT COALESCE(SUM(b.outstandingBalance), 0) FROM Bill b WHERE b.status IN ('APPROVED', 'OVERDUE')")
    BigDecimal sumOutstandingBalance();
}
