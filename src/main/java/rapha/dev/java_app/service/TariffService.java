package rapha.dev.java_app.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.entity.TariffTier;
import rapha.dev.java_app.domain.enums.MeterType;
import rapha.dev.java_app.domain.enums.TariffType;
import rapha.dev.java_app.domain.repository.TariffRepository;
import rapha.dev.java_app.dto.request.TariffRequest;
import rapha.dev.java_app.dto.request.TariffTierRequest;
import rapha.dev.java_app.dto.response.TariffResponse;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.exception.ResourceNotFoundException;
import rapha.dev.java_app.util.EntityMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffRepository tariffRepository;

    @Transactional
    public TariffResponse createTariffVersion(TariffRequest request) {
        validateTariffRequest(request);

        Integer nextVersion = tariffRepository.findTopByMeterTypeOrderByVersionNoDesc(request.meterType())
                .map(tariff -> tariff.getVersionNo() + 1)
                .orElse(1);

        deactivatePreviousVersions(request.meterType(), request.effectiveFrom());

        Tariff tariff = Tariff.builder()
                .tariffName(request.tariffName())
                .meterType(request.meterType())
                .tariffType(request.tariffType())
                .fixedCharge(request.fixedCharge())
                .vatPercentage(request.vatPercentage())
                .penaltyPercentage(request.penaltyPercentage())
                .flatRatePerUnit(request.flatRatePerUnit())
                .versionNo(nextVersion)
                .effectiveFrom(request.effectiveFrom())
                .active(true)
                .build();

        if (request.tariffType() == TariffType.TIER_BASED && request.tiers() != null) {
            for (TariffTierRequest tierRequest : request.tiers()) {
                TariffTier tier = TariffTier.builder()
                        .tariff(tariff)
                        .minUnit(tierRequest.minUnit())
                        .maxUnit(tierRequest.maxUnit())
                        .ratePerUnit(tierRequest.ratePerUnit())
                        .build();
                tariff.getTiers().add(tier);
            }
        }

        return EntityMapper.toTariffResponse(tariffRepository.save(tariff));
    }

    @Transactional(readOnly = true)
    public TariffResponse getTariffById(Long id) {
        return tariffRepository.findById(id)
                .map(EntityMapper::toTariffResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tariff not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> getTariffsByMeterType(MeterType meterType) {
        return tariffRepository.findByMeterTypeOrderByVersionNoDesc(meterType).stream()
                .map(EntityMapper::toTariffResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TariffResponse> getAllTariffs() {
        return tariffRepository.findAllByOrderByMeterTypeAscVersionNoDesc().stream()
                .map(EntityMapper::toTariffResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TariffResponse getActiveTariff(MeterType meterType, LocalDate billingDate) {
        LocalDate date = billingDate != null ? billingDate : LocalDate.now();
        return EntityMapper.toTariffResponse(findActiveTariffForBilling(meterType, date));
    }

    @Transactional(readOnly = true)
    public Tariff findActiveTariffForBilling(MeterType meterType, LocalDate billingDate) {
        List<Tariff> tariffs = tariffRepository.findActiveTariffsForDate(meterType, billingDate);
        if (tariffs.isEmpty()) {
            throw new ResourceNotFoundException("No active tariff found for " + meterType + " on " + billingDate);
        }
        return tariffs.getFirst();
    }

    private void deactivatePreviousVersions(MeterType meterType, LocalDate effectiveFrom) {
        List<Tariff> existing = tariffRepository.findByMeterTypeOrderByVersionNoDesc(meterType);
        for (Tariff tariff : existing) {
            if (Boolean.TRUE.equals(tariff.getActive())) {
                tariff.setActive(false);
                tariff.setEffectiveTo(effectiveFrom.minusDays(1));
                tariffRepository.save(tariff);
            }
        }
    }

    private void validateTariffRequest(TariffRequest request) {
        if (request.tariffType() == TariffType.FLAT_RATE && request.flatRatePerUnit() == null) {
            throw new BusinessRuleException("Flat rate tariff requires flatRatePerUnit");
        }
        if (request.tariffType() == TariffType.TIER_BASED
                && (request.tiers() == null || request.tiers().isEmpty())) {
            throw new BusinessRuleException("Tier-based tariff requires at least one tier");
        }
    }
}
