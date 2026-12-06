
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

    /**
     * Calculates dirty price using a flat annual yield.
     *
     * Assumptions:
     * 1. Yield is a nominal annual rate.
     * 2. Compounding frequency matches coupon frequency.
     * 3. Cash flows on or before valuation date are excluded.
     * 4. The supplied day-count convention is used for discounting.
     */
    public BigDecimal calculateDirtyPrice(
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

        int paymentsPerYear = frequency.getPaymentsPerYear();

        BigDecimal compoundingFrequency =
                BigDecimal.valueOf(paymentsPerYear);

        BigDecimal periodicYield = annualYield.divide(
                compoundingFrequency,
                16,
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

        return dirtyPrice.setScale(
                PRICE_SCALE,
                RoundingMode.HALF_EVEN
        );
    }

    /**
     * Calculates dirty price using a continuously compounded
     * zero-rate curve.
     *
     * Each future cash flow is discounted using the zero rate
     * corresponding to its maturity from the valuation date.
     *
     * The curve must cover every future cash-flow maturity.
     */
    public BigDecimal calculateDirtyPrice(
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

            // Ignore cash flows already paid or due on valuation date.
            if (!paymentDate.isAfter(valuationDate)) {
                continue;
            }

            BigDecimal maturity = DayCountCalculator.yearFraction(
                    valuationDate,
                    paymentDate,
                    convention
            );

            // Uses continuous compounding: DF(t) = exp(-r(t) * t).
            BigDecimal discountFactor =
                    zeroRateCurve.getDiscountFactor(maturity);

            BigDecimal discountedCashFlow =
                    cashFlow.getTotalAmount().multiply(discountFactor);

            dirtyPrice = dirtyPrice.add(discountedCashFlow);
        }

        return dirtyPrice.setScale(
                PRICE_SCALE,
                RoundingMode.HALF_EVEN
        );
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
