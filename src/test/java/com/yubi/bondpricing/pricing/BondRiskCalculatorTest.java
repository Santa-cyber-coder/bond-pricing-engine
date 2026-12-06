
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.*;
import com.yubi.bondpricing.convention.DayCountConvention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondRiskCalculatorTest {

    private final BondRiskCalculator riskCalculator =
            new BondRiskCalculator();

    private final BondPriceCalculator priceCalculator =
            new BondPriceCalculator();

    private static final LocalDate VALUATION_DATE =
            LocalDate.of(2026, 1, 1);

    private static final BigDecimal BASE_YIELD =
            new BigDecimal("0.05");

    private static final BigDecimal YIELD_STEP =
            new BigDecimal("0.0001");

    private CashFlowSchedule createSchedule() {
        return new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        ));
    }

    private BigDecimal priceAtYield(BigDecimal annualYield) {
        return priceCalculator.calculateDirtyPrice(
                createSchedule(),
                VALUATION_DATE,
                annualYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );
    }

    @Test
    void macaulayDurationShouldBePositive() {

        BigDecimal duration = riskCalculator.calculateMacaulayDuration(
                createSchedule(),
                VALUATION_DATE,
                BASE_YIELD,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(duration.signum() > 0);
    }

    @Test
    void macaulayDurationShouldBeLessThanFinalMaturityTime() {

        BigDecimal duration = riskCalculator.calculateMacaulayDuration(
                createSchedule(),
                VALUATION_DATE,
                BASE_YIELD,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal finalMaturityTime =
                new BigDecimal("2.0027397260273973");

        assertTrue(duration.compareTo(finalMaturityTime) < 0);
    }

    @Test
    void zeroYieldDurationShouldEqualPresentValueWeightedAverageTime() {

        BigDecimal duration = riskCalculator.calculateMacaulayDuration(
                createSchedule(),
                VALUATION_DATE,
                BigDecimal.ZERO,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(duration.compareTo(BigDecimal.ZERO) > 0);
        assertTrue(duration.compareTo(new BigDecimal("2.01")) < 0);
    }

    @Test
    void durationShouldRejectNullSchedule() {

        assertThrows(
                NullPointerException.class,
                () -> riskCalculator.calculateMacaulayDuration(
                        null,
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void modifiedDurationShouldBePositive() {

        BigDecimal modifiedDuration =
                riskCalculator.calculateModifiedDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        assertTrue(modifiedDuration.signum() > 0);
    }

    @Test
    void modifiedDurationShouldBeLessThanMacaulayDurationForPositiveYield() {

        BigDecimal macaulayDuration =
                riskCalculator.calculateMacaulayDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal modifiedDuration =
                riskCalculator.calculateModifiedDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        assertTrue(
                modifiedDuration.compareTo(macaulayDuration) < 0
        );
    }

    @Test
    void modifiedDurationShouldFollowStandardFormula() {

        BigDecimal macaulayDuration =
                riskCalculator.calculateMacaulayDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal modifiedDuration =
                riskCalculator.calculateModifiedDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal expected = macaulayDuration.divide(
                BigDecimal.ONE.add(BASE_YIELD),
                16,
                java.math.RoundingMode.HALF_EVEN
        );

        BigDecimal difference = modifiedDuration
                .subtract(expected)
                .abs();

        assertTrue(
                difference.compareTo(new BigDecimal("0.0000000001")) < 0
        );
    }

    @Test
    void modifiedDurationShouldRejectNullSchedule() {

        assertThrows(
                NullPointerException.class,
                () -> riskCalculator.calculateModifiedDuration(
                        null,
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void convexityShouldBePositive() {

        BigDecimal convexity = riskCalculator.calculateConvexity(
                createSchedule(),
                VALUATION_DATE,
                BASE_YIELD,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(convexity.signum() > 0);
    }

    @Test
    void convexityShouldBeGreaterAtLowerYield() {

        BigDecimal lowYieldConvexity =
                riskCalculator.calculateConvexity(
                        createSchedule(),
                        VALUATION_DATE,
                        new BigDecimal("0.03"),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal highYieldConvexity =
                riskCalculator.calculateConvexity(
                        createSchedule(),
                        VALUATION_DATE,
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        assertTrue(
                lowYieldConvexity.compareTo(highYieldConvexity) > 0
        );
    }

    @Test
    void convexityShouldRejectNullSchedule() {

        assertThrows(
                NullPointerException.class,
                () -> riskCalculator.calculateConvexity(
                        null,
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void convexityShouldRejectBondWithoutFutureCashFlows() {

        CashFlowSchedule pastSchedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                )
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> riskCalculator.calculateConvexity(
                        pastSchedule,
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void modifiedDurationShouldAgreeWithFiniteDifferencePriceSensitivity() {

        BigDecimal basePrice = priceAtYield(BASE_YIELD);

        BigDecimal lowerYieldPrice =
                priceAtYield(BASE_YIELD.subtract(YIELD_STEP));

        BigDecimal higherYieldPrice =
                priceAtYield(BASE_YIELD.add(YIELD_STEP));

        BigDecimal finiteDifferenceDuration =
                lowerYieldPrice.subtract(higherYieldPrice)
                        .divide(
                                YIELD_STEP.multiply(BigDecimal.valueOf(2))
                                        .multiply(basePrice),
                                16,
                                java.math.RoundingMode.HALF_EVEN
                        );

        BigDecimal calculatedDuration =
                riskCalculator.calculateModifiedDuration(
                        createSchedule(),
                        VALUATION_DATE,
                        BASE_YIELD,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal difference = calculatedDuration
                .subtract(finiteDifferenceDuration)
                .abs();

        assertTrue(
                difference.compareTo(new BigDecimal("0.000001")) < 0,
                "Modified duration should agree with finite-difference price sensitivity"
        );
    }
    @Test
    void convexityShouldAgreeWithFiniteDifferencePriceCurvature() {
        BigDecimal convexityYieldStep = new BigDecimal("0.001");
        BigDecimal basePrice = priceAtYield(BASE_YIELD);
        BigDecimal lowerYieldPrice =
        priceAtYield(BASE_YIELD.subtract(convexityYieldStep));
        BigDecimal higherYieldPrice =
        priceAtYield(BASE_YIELD.add(convexityYieldStep));
        BigDecimal secondDifference =
        higherYieldPrice
        .subtract(basePrice.multiply(BigDecimal.valueOf(2)))
        .add(lowerYieldPrice);
        BigDecimal stepSquared =
        convexityYieldStep.multiply(convexityYieldStep);
        BigDecimal finiteDifferenceConvexity =
        secondDifference.divide(
            stepSquared.multiply(basePrice),
            16,
            java.math.RoundingMode.HALF_EVEN
        );
        BigDecimal calculatedConvexity =
        riskCalculator.calculateConvexity(
            createSchedule(),
            VALUATION_DATE,
            BASE_YIELD,
            CouponFrequency.ANNUAL,
            DayCountConvention.ACT_365_FIXED
        );
        BigDecimal difference = calculatedConvexity
        .subtract(finiteDifferenceConvexity)
        .abs();
        assertTrue(
            difference.compareTo(new BigDecimal("0.00001")) < 0,
            "Convexity should agree with finite-difference price curvature"
        );
    } 
}
