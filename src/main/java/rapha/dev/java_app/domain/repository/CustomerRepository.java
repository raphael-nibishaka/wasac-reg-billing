package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rapha.dev.java_app.domain.entity.Customer;
import rapha.dev.java_app.domain.enums.CustomerStatus;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserId(Long userId);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByNationalId(String nationalId);

    boolean existsByNationalId(String nationalId);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByNationalIdAndIdNot(String nationalId, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    long countByStatus(CustomerStatus status);
}
