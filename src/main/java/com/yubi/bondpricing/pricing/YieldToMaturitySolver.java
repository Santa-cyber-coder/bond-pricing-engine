
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class YieldToMaturitySolver {

    private static final int MAX_ITERATIONS = 200;
    private static final int YIELD_SCALE = 16;

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.00000001");

    private final BondPriceCalculator priceCalculator;

    public YieldToMaturitySolver() {
        this.priceCalculator = new BondPriceCalculator();
    }

    public BigDecimal solve(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal marketPrice,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Schedule is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");
        Objects.requireNonNull(marketPrice, "Market price is required");
        Objects.requireNonNull(frequency, "Frequency is required");
        Objects.requireNonNull(convention, "Convention is required");

        if (marketPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be positive"
            );
        }

        BigDecimal low = new BigDecimal("-0.99");
        BigDecimal high = new BigDecimal("10.00");

        BigDecimal lowPrice = priceCalculator.calculateDirtyPrice(
                schedule, valuationDate, low, frequency, convention
        );

        BigDecimal highPrice = priceCalculator.calculateDirtyPrice(
                schedule, valuationDate, high, frequency, convention
        );

        // A valid bracket must contain the target price.
        if (marketPrice.compareTo(lowPrice) > 0
                || marketPrice.compareTo(highPrice) < 0) {
            throw new IllegalArgumentException(
                    "Market price is outside the supported yield range"
            );
        }

        for (int i = 0; i < MAX_ITERATIONS; i++) {

            BigDecimal mid = low.add(high)
                    .divide(BigDecimal.valueOf(2), YIELD_SCALE,
                            RoundingMode.HALF_EVEN);

            BigDecimal calculatedPrice =
                    priceCalculator.calculateDirtyPrice(
                            schedule,
                            valuationDate,
                            mid,
                            frequency,
                            convention
                    );

            BigDecimal difference =
                    calculatedPrice.subtract(marketPrice).abs();

            if (difference.compareTo(TOLERANCE) <= 0) {
                return mid;
            }

            // Higher yield means lower bond price.
            if (calculatedPrice.compareTo(marketPrice) > 0) {
                low = mid;
            } else {
                high = mid;
            }
        }

        throw new ArithmeticException(
                "Yield solver did not converge within iteration limit"
        );
    }
}
