package rapha.dev.java_app.service;

import org.springframework.stereotype.Component;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.domain.entity.TariffTier;
import rapha.dev.java_app.domain.enums.TariffType;
import rapha.dev.java_app.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;

@Component
public class BillingCalculator {

    public BigDecimal calculateConsumptionCharge(Tariff tariff, BigDecimal unitsConsumed) {
        if (tariff.getTariffType() == TariffType.FLAT_RATE) {
            if (tariff.getFlatRatePerUnit() == null) {
                throw new BusinessRuleException("Flat rate tariff requires flatRatePerUnit");
            }
            return tariff.getFlatRatePerUnit().multiply(unitsConsumed).setScale(2, RoundingMode.HALF_UP);
        }

        if (tariff.getTiers() == null || tariff.getTiers().isEmpty()) {
            throw new BusinessRuleException("Tier-based tariff requires at least one tier");
        }

        BigDecimal remaining = unitsConsumed;
        BigDecimal total = BigDecimal.ZERO;

        for (TariffTier tier : tariff.getTiers().stream()
                .sorted(Comparator.comparing(TariffTier::getMinUnit))
                .toList()) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal tierCapacity = tier.getMaxUnit() != null
                    ? tier.getMaxUnit().subtract(tier.getMinUnit())
                    : remaining;

            if (tierCapacity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal unitsInTier = remaining.min(tierCapacity);
            total = total.add(unitsInTier.multiply(tier.getRatePerUnit()));
            remaining = remaining.subtract(unitsInTier);
        }

        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessRuleException("Consumption exceeds configured tariff tiers");
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTax(BigDecimal subtotal, BigDecimal vatPercentage) {
        return subtotal.multiply(vatPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculatePenalty(BigDecimal outstandingBalance, BigDecimal penaltyPercentage) {
        if (penaltyPercentage == null || penaltyPercentage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return outstandingBalance.multiply(penaltyPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
