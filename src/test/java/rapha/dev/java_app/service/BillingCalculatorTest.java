package rapha.dev.java_app.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rapha.dev.java_app.domain.entity.Tariff;
import rapha.dev.java_app.exception.BusinessRuleException;
import rapha.dev.java_app.support.TestFixtures;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BillingCalculatorTest {

    private BillingCalculator billingCalculator;

    @BeforeEach
    void setUp() {
        billingCalculator = new BillingCalculator();
    }

    @Test
    void calculateConsumptionCharge_flatRate() {
        Tariff tariff = TestFixtures.flatWaterTariff();
        BigDecimal charge = billingCalculator.calculateConsumptionCharge(tariff, BigDecimal.valueOf(50));
        assertThat(charge).isEqualByComparingTo("17500.00");
    }

    @Test
    void calculateConsumptionCharge_tierBased() {
        Tariff tariff = TestFixtures.tierElectricityTariff();
        BigDecimal charge = billingCalculator.calculateConsumptionCharge(tariff, BigDecimal.valueOf(80));
        assertThat(charge).isEqualByComparingTo("11400.00");
    }

    @Test
    void calculateConsumptionCharge_exceedsTiers_throws() {
        Tariff tariff = TestFixtures.tierElectricityTariff();
        tariff.getTiers().remove(1);

        assertThatThrownBy(() -> billingCalculator.calculateConsumptionCharge(tariff, BigDecimal.valueOf(100)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exceeds configured tariff tiers");
    }

    @Test
    void calculateConsumptionCharge_flatRateMissingRate_throws() {
        Tariff tariff = TestFixtures.flatWaterTariff();
        tariff.setFlatRatePerUnit(null);

        assertThatThrownBy(() -> billingCalculator.calculateConsumptionCharge(tariff, BigDecimal.TEN))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("flatRatePerUnit");
    }

    @Test
    void calculateTax() {
        BigDecimal tax = billingCalculator.calculateTax(BigDecimal.valueOf(1000), BigDecimal.valueOf(18));
        assertThat(tax).isEqualByComparingTo("180.00");
    }

    @Test
    void calculatePenalty() {
        BigDecimal penalty = billingCalculator.calculatePenalty(BigDecimal.valueOf(10000), BigDecimal.valueOf(5));
        assertThat(penalty).isEqualByComparingTo("500.00");
    }

    @Test
    void calculatePenalty_zeroPercentage() {
        BigDecimal penalty = billingCalculator.calculatePenalty(BigDecimal.valueOf(10000), BigDecimal.ZERO);
        assertThat(penalty).isEqualByComparingTo("0");
    }
}
