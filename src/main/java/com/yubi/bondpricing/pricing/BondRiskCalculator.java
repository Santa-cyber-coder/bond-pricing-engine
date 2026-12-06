
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.convention.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class BondRiskCalculator {

    private static final int SCALE = 16;

    private final BondPriceCalculator priceCalculator;

    public BondRiskCalculator() {
        this(new BondPriceCalculator());
    }

    public BondRiskCalculator(BondPriceCalculator priceCalculator) {
        this.priceCalculator = Objects.requireNonNull(
                priceCalculator,
                "Price calculator is required"
        );
    }

    /**
     * Calculates Macaulay duration in years.
     */
    public BigDecimal calculateMacaulayDuration(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Schedule is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(annualYield, "Yield is required");
        Objects.requireNonNull(frequency, "Frequency is required");
        Objects.requireNonNull(convention, "Convention is required");

        BigDecimal bondPrice = priceCalculator.calculateDirtyPriceUnrounded(
                schedule,
                valuationDate,
                annualYield,
                frequency,
                convention
        );

        if (bondPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Bond price must be positive to calculate duration"
            );
        }

        BigDecimal weightedTime = BigDecimal.ZERO;

        BigDecimal paymentsPerYear = BigDecimal.valueOf(
                frequency.getPaymentsPerYear()
        );

        BigDecimal periodicYield = annualYield.divide(
                paymentsPerYear,
                SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal discountBase = BigDecimal.ONE.add(periodicYield);

        if (discountBase.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Yield produces an invalid discount base"
            );
        }

        for (CashFlow cashFlow : schedule.getCashFlows()) {

            if (!cashFlow.getPaymentDate().isAfter(valuationDate)) {
                continue;
            }

            BigDecimal time = DayCountCalculator.yearFraction(
                    valuationDate,
                    cashFlow.getPaymentDate(),
                    convention
            );

            BigDecimal periods = time.multiply(paymentsPerYear);

            BigDecimal discountFactor = DecimalMath.pow(
                    discountBase,
                    periods.negate()
            );

            BigDecimal presentValue = cashFlow.getTotalAmount()
                    .multiply(discountFactor);

            weightedTime = weightedTime.add(
                    time.multiply(presentValue)
            );
        }

        return weightedTime.divide(
                bondPrice,
                SCALE,
                RoundingMode.HALF_EVEN
        );
    }

    /**
     * Calculates modified duration for nominal annual yield
     * compounded at the selected coupon frequency.
     */
    public BigDecimal calculateModifiedDuration(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(annualYield, "Yield is required");
        Objects.requireNonNull(frequency, "Frequency is required");

        BigDecimal macaulayDuration = calculateMacaulayDuration(
                schedule,
                valuationDate,
                annualYield,
                frequency,
                convention
        );

        BigDecimal periodicYield = annualYield.divide(
                BigDecimal.valueOf(frequency.getPaymentsPerYear()),
                SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal denominator = BigDecimal.ONE.add(periodicYield);

        if (denominator.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Yield produces an invalid modified duration"
            );
        }

        return macaulayDuration.divide(
                denominator,
                SCALE,
                RoundingMode.HALF_EVEN
        );
    }

    /**
     * Calculates annual-yield convexity.
     */
    public BigDecimal calculateConvexity(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Schedule is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(annualYield, "Yield is required");
        Objects.requireNonNull(frequency, "Frequency is required");
        Objects.requireNonNull(convention, "Convention is required");

        BigDecimal bondPrice = priceCalculator.calculateDirtyPriceUnrounded(
                schedule,
                valuationDate,
                annualYield,
                frequency,
                convention
        );

        if (bondPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Bond price must be positive to calculate convexity"
            );
        }

        BigDecimal paymentsPerYear = BigDecimal.valueOf(
                frequency.getPaymentsPerYear()
        );

        BigDecimal periodicYield = annualYield.divide(
                paymentsPerYear,
                SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal discountBase = BigDecimal.ONE.add(periodicYield);

        if (discountBase.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Yield produces an invalid discount base"
            );
        }

        BigDecimal discountBaseSquared = discountBase.multiply(
                discountBase
        );

        BigDecimal inverseFrequency = BigDecimal.ONE.divide(
                paymentsPerYear,
                SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal weightedConvexity = BigDecimal.ZERO;

        for (CashFlow cashFlow : schedule.getCashFlows()) {

            if (!cashFlow.getPaymentDate().isAfter(valuationDate)) {
                continue;
            }

            BigDecimal time = DayCountCalculator.yearFraction(
                    valuationDate,
                    cashFlow.getPaymentDate(),
                    convention
            );

            BigDecimal periods = time.multiply(paymentsPerYear);

            BigDecimal discountFactor = DecimalMath.pow(
                    discountBase,
                    periods.negate()
            );

            BigDecimal presentValue = cashFlow.getTotalAmount()
                    .multiply(discountFactor);

            BigDecimal timeFactor = time.multiply(
                    time.add(inverseFrequency)
            );

            BigDecimal convexityContribution = presentValue
                    .multiply(timeFactor)
                    .divide(
                            discountBaseSquared,
                            SCALE,
                            RoundingMode.HALF_EVEN
                    );

            weightedConvexity = weightedConvexity.add(
                    convexityContribution
            );
        }

        return weightedConvexity.divide(
                bondPrice,
                SCALE,
                RoundingMode.HALF_EVEN
        );
    }
}
