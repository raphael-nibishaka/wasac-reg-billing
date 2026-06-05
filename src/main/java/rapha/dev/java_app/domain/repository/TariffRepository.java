package rapha.dev.java_app.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.enums.MeterType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    @Query("""
            SELECT t FROM Tariff t
            WHERE t.meterType = :meterType
              AND t.active = true
              AND t.effectiveFrom <= :billingDate
              AND (t.effectiveTo IS NULL OR t.effectiveTo >= :billingDate)
            ORDER BY t.versionNo DESC
            """)
    List<Tariff> findActiveTariffsForDate(@Param("meterType") MeterType meterType,
                                          @Param("billingDate") LocalDate billingDate);

    List<Tariff> findByMeterTypeOrderByVersionNoDesc(MeterType meterType);

    Optional<Tariff> findTopByMeterTypeOrderByVersionNoDesc(MeterType meterType);

    List<Tariff> findAllByOrderByMeterTypeAscVersionNoDesc();
}
