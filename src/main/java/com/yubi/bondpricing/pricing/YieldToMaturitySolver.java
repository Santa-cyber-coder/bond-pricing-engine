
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

    private static final BigDecimal MIN_YIELD =
            new BigDecimal("-0.99");

    private static final BigDecimal INITIAL_MAX_YIELD =
            new BigDecimal("10.00");

    private static final BigDecimal MAX_SUPPORTED_YIELD =
            new BigDecimal("1000.00");

    private final BondPriceCalculator priceCalculator;

    public YieldToMaturitySolver(BondPriceCalculator priceCalculator) {
        this.priceCalculator = Objects.requireNonNull(
                priceCalculator,
                "Price calculator is required"
        );
    }

    // Retained for existing tests and manual instantiation.
    public YieldToMaturitySolver() {
        this(new BondPriceCalculator());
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

        BigDecimal low = MIN_YIELD;
        BigDecimal high = INITIAL_MAX_YIELD;

        BigDecimal lowPrice = calculatePrice(
                schedule, valuationDate, low, frequency, convention
        );

        if (marketPrice.compareTo(lowPrice) > 0) {
            throw new IllegalArgumentException(
                    "Market price is outside the supported yield range"
            );
        }

        BigDecimal highPrice = calculatePrice(
                schedule, valuationDate, high, frequency, convention
        );

        // Expand the upper yield boundary when required.
        while (highPrice.compareTo(marketPrice) > 0
                && high.compareTo(MAX_SUPPORTED_YIELD) < 0) {

            high = high.multiply(BigDecimal.valueOf(2));

            if (high.compareTo(MAX_SUPPORTED_YIELD) > 0) {
                high = MAX_SUPPORTED_YIELD;
            }

            highPrice = calculatePrice(
                    schedule, valuationDate, high, frequency, convention
            );
        }

        if (highPrice.compareTo(marketPrice) > 0) {
            throw new IllegalArgumentException(
                    "Market price is outside the supported yield range"
            );
        }

        for (int i = 0; i < MAX_ITERATIONS; i++) {

            BigDecimal mid = low.add(high)
                    .divide(
                            BigDecimal.valueOf(2),
                            YIELD_SCALE,
                            RoundingMode.HALF_EVEN
                    );

            BigDecimal calculatedPrice = calculatePrice(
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

    private BigDecimal calculatePrice(
            CashFlowSchedule schedule,
            LocalDate valuationDate,
            BigDecimal yield,
            CouponFrequency frequency,
            DayCountConvention convention) {

        return priceCalculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                yield,
                frequency,
                convention
        );
    }
}
