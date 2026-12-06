package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.*;
import com.yubi.bondpricing.convention.DayCountConvention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class YieldToMaturitySolverTest {

    private final BondPriceCalculator calculator =
            new BondPriceCalculator();

    private final YieldToMaturitySolver solver =
            new YieldToMaturitySolver();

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

    @Test
    void shouldRecoverKnownYieldFromMarketPrice() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);
        BigDecimal knownYield = new BigDecimal("0.05");

        BigDecimal marketPrice = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                knownYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal recoveredYield = solver.solve(
                schedule,
                valuationDate,
                marketPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                recoveredYield.subtract(knownYield).abs()
                        .compareTo(new BigDecimal("0.000001")) < 0,
                "Solver should recover the original positive yield"
        );
    }

    @Test
    void shouldRecoverNegativeYieldFromMarketPrice() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);
        BigDecimal knownYield = new BigDecimal("-0.02");

        BigDecimal marketPrice = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                knownYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal recoveredYield = solver.solve(
                schedule,
                valuationDate,
                marketPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                recoveredYield.subtract(knownYield).abs()
                        .compareTo(new BigDecimal("0.000001")) < 0,
                "Solver should recover a valid negative yield"
        );
    }

    @Test
    void shouldRecoverYieldAboveInitialUpperBound() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);
        BigDecimal knownYield = new BigDecimal("25.00");

        BigDecimal marketPrice = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                knownYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal recoveredYield = solver.solve(
                schedule,
                valuationDate,
                marketPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                recoveredYield.subtract(knownYield).abs()
                        .compareTo(new BigDecimal("0.000001")) < 0,
                "Solver should expand its upper bracket to recover high yields"
        );
    }

    @Test
    void higherMarketPriceShouldProduceLowerYield() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        BigDecimal lowerPrice = new BigDecimal("950.00");
        BigDecimal higherPrice = new BigDecimal("1050.00");

        BigDecimal yieldAtLowerPrice = solver.solve(
                schedule,
                valuationDate,
                lowerPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal yieldAtHigherPrice = solver.solve(
                schedule,
                valuationDate,
                higherPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                yieldAtHigherPrice.compareTo(yieldAtLowerPrice) < 0,
                "Higher bond prices should correspond to lower yields"
        );
    }

    @Test
    void zeroYieldShouldBeRecoveredForUndiscountedPrice() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        BigDecimal marketPrice = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                BigDecimal.ZERO,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal recoveredYield = solver.solve(
                schedule,
                valuationDate,
                marketPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                recoveredYield.abs()
                        .compareTo(new BigDecimal("0.000001")) < 0,
                "Solver should recover zero yield"
        );
    }

    @Test
    void recoveredYieldShouldReproduceOriginalMarketPrice() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);
        BigDecimal knownYield = new BigDecimal("0.075");

        BigDecimal originalMarketPrice = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                knownYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal recoveredYield = solver.solve(
                schedule,
                valuationDate,
                originalMarketPrice,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal repricedAmount = calculator.calculateDirtyPrice(
                schedule,
                valuationDate,
                recoveredYield,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                repricedAmount.subtract(originalMarketPrice).abs()
                        .compareTo(new BigDecimal("0.00000002")) <= 0,
                "Recovered yield should reproduce the original dirty price"
        );
    }

    @Test
    void nonPositiveMarketPriceShouldBeRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> solver.solve(
                        createSchedule(),
                        LocalDate.of(2026, 1, 1),
                        BigDecimal.ZERO,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void marketPriceOutsideSupportedYieldRangeShouldBeRejected() {

        CashFlowSchedule schedule = createSchedule();
        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        BigDecimal maximumSupportedPrice =
                calculator.calculateDirtyPrice(
                        schedule,
                        valuationDate,
                        new BigDecimal("-0.99"),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                );

        BigDecimal unsupportedPrice =
                maximumSupportedPrice.add(BigDecimal.ONE);

        assertThrows(
                IllegalArgumentException.class,
                () -> solver.solve(
                        schedule,
                        valuationDate,
                        unsupportedPrice,
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }
}