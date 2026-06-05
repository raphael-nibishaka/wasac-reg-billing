package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rapha.dev.java_app.domain.entity.Meter;
import rapha.dev.java_app.domain.enums.MeterStatus;

import java.util.List;
import java.util.Optional;

public interface MeterRepository extends JpaRepository<Meter, Long> {

    Optional<Meter> findByMeterNumber(String meterNumber);

    boolean existsByMeterNumber(String meterNumber);

    List<Meter> findByCustomerId(Long customerId);

    long countByStatus(MeterStatus status);
}
