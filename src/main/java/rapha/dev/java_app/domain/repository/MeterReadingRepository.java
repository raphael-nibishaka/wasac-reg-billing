package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rapha.dev.java_app.domain.entity.MeterReading;

import java.util.List;
import java.util.Optional;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {

    boolean existsByMeterIdAndReadingMonthAndReadingYear(Long meterId, Integer month, Integer year);

    Optional<MeterReading> findTopByMeterIdOrderByReadingYearDescReadingMonthDesc(Long meterId);

    List<MeterReading> findByMeterIdOrderByReadingYearDescReadingMonthDesc(Long meterId);

    @Query("SELECT mr FROM MeterReading mr WHERE mr.id NOT IN (SELECT b.reading.id FROM Bill b)")
    List<MeterReading> findUnbilledReadings();

    @Query("SELECT COUNT(mr) FROM MeterReading mr WHERE mr.id NOT IN (SELECT b.reading.id FROM Bill b)")
    long countUnbilledReadings();
}
