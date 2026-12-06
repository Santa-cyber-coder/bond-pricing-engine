
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.marketdata.ZeroRateCurve;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class BondPriceCalculator {

    private static final int PRICE_SCALE = 8;
    private static final int YIELD_SCALE = 16;

    /**
     * Calculates dirty price using a flat annual yield.
     * Public result is rounded to 8 decimal places.
     */
    public BigDecimal calculateDirtyPrice(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        return calculateDirtyPriceUnrounded(
                schedule,
                valuationDate,
                annualYield,
                frequency,
                convention
        ).setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Internal unrounded flat-yield price.
     * Used by risk calculations to avoid premature rounding.
     */
    BigDecimal calculateDirtyPriceUnrounded(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Cash flow schedule is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(annualYield, "Annual yield is required");
        Objects.requireNonNull(frequency, "Coupon frequency is required");
        Objects.requireNonNull(convention, "Day-count convention is required");

        BigDecimal compoundingFrequency = BigDecimal.valueOf(
                frequency.getPaymentsPerYear()
        );

        BigDecimal periodicYield = annualYield.divide(
                compoundingFrequency,
                YIELD_SCALE,
                RoundingMode.HALF_EVEN
        );

        BigDecimal base = BigDecimal.ONE.add(periodicYield);

        if (base.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Yield produces an invalid discount factor"
            );
        }

        BigDecimal dirtyPrice = BigDecimal.ZERO;

        for (CashFlow cashFlow : schedule.getCashFlows()) {

            LocalDate paymentDate = cashFlow.getPaymentDate();

            if (!paymentDate.isAfter(valuationDate)) {
                continue;
            }

            BigDecimal yearFraction = DayCountCalculator.yearFraction(
                    valuationDate,
                    paymentDate,
                    convention
            );

            BigDecimal periods = yearFraction.multiply(
                    compoundingFrequency
            );

            BigDecimal discountFactor = DecimalMath.pow(
                    base,
                    periods.negate()
            );

            BigDecimal discountedCashFlow = cashFlow.getTotalAmount()
                    .multiply(discountFactor);

            dirtyPrice = dirtyPrice.add(discountedCashFlow);
        }

        return dirtyPrice;
    }

    /**
     * Calculates dirty price using a continuously compounded
     * zero-rate curve. Public result is rounded to 8 decimals.
     */
    public BigDecimal calculateDirtyPrice(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            ZeroRateCurve zeroRateCurve,
            DayCountConvention convention) {

        return calculateDirtyPriceUnrounded(
                schedule,
                valuationDate,
                zeroRateCurve,
                convention
        ).setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);
    }

    /**
     * Internal unrounded zero-curve price.
     */
    BigDecimal calculateDirtyPriceUnrounded(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            ZeroRateCurve zeroRateCurve,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Cash flow schedule is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(zeroRateCurve, "Zero-rate curve is required");
        Objects.requireNonNull(convention, "Day-count convention is required");

        BigDecimal dirtyPrice = BigDecimal.ZERO;

        for (CashFlow cashFlow : schedule.getCashFlows()) {

            LocalDate paymentDate = cashFlow.getPaymentDate();

            if (!paymentDate.isAfter(valuationDate)) {
                continue;
            }

            BigDecimal maturity = DayCountCalculator.yearFraction(
                    valuationDate,
                    paymentDate,
                    DayCountConvention.ACT_365_FIXED
            );

            BigDecimal discountFactor =
                    zeroRateCurve.getDiscountFactor(maturity);

            BigDecimal discountedCashFlow =
                    cashFlow.getTotalAmount().multiply(discountFactor);

            dirtyPrice = dirtyPrice.add(discountedCashFlow);
        }

        return dirtyPrice;
    }

    /**
     * Calculates clean price by subtracting accrued interest
     * from the flat-yield dirty price.
     */
    public BigDecimal calculateCleanPrice(
            CashFlowSchedule schedule,
            LocalDate settlementDate,
            BigDecimal annualYield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        BigDecimal dirtyPrice = calculateDirtyPrice(
                schedule,
                settlementDate,
                annualYield,
                frequency,
                convention
        );

        AccruedInterestCalculator accruedInterestCalculator =
                new AccruedInterestCalculator();

        BigDecimal accruedInterest = accruedInterestCalculator.calculate(
                schedule,
                settlementDate,
                convention
        );

        return dirtyPrice.subtract(accruedInterest)
                .setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);
    }
}
