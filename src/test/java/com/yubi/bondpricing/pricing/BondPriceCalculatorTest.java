
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.*;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.marketdata.ZeroRateCurve;
import com.yubi.bondpricing.marketdata.ZeroRatePoint;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPriceCalculatorTest {

    private final BondPriceCalculator calculator =
            new BondPriceCalculator();

    @Test
    void zeroYieldShouldReturnSumOfFutureCashFlows() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                BigDecimal.ZERO,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                price.compareTo(new BigDecimal("1080.00000000"))
        );
    }

    @Test
    void positiveYieldShouldProducePriceBelowUndiscountedCashFlows() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.05"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(price.compareTo(new BigDecimal("1080.00")) < 0);
        assertTrue(price.signum() > 0);
    }

    @Test
    void bondPriceShouldDecreaseWhenYieldIncreases() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        BigDecimal lowerYieldPrice = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.04"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal higherYieldPrice = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.06"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                higherYieldPrice.compareTo(lowerYieldPrice) < 0,
                "Bond price should decrease when yield increases"
        );
    }

    @Test
    void cashFlowsOnOrBeforeValuationDateShouldBeExcluded() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        ));

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                BigDecimal.ZERO,
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                price.compareTo(new BigDecimal("1040.00000000"))
        );
    }

    @Test
    void valuationDateAfterMaturityShouldReturnZero() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2029, 1, 1),
                new BigDecimal("0.05"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                price.compareTo(BigDecimal.ZERO.setScale(8))
        );
    }

    @Test
    void yieldThatMakesDiscountBaseZeroOrNegativeShouldBeRejected() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                )
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDirtyPrice(
                        schedule,
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-1.00"),
                        CouponFrequency.ANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void cleanPriceShouldEqualDirtyPriceMinusAccruedInterest() {

        CashFlowScheduleGenerator generator =
                new CashFlowScheduleGenerator();

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        AccruedInterestCalculator accruedCalculator =
                new AccruedInterestCalculator();

        LocalDate settlementDate = LocalDate.of(2026, 4, 1);
        BigDecimal yield = new BigDecimal("0.06");

        BigDecimal dirtyPrice = calculator.calculateDirtyPrice(
                schedule,
                settlementDate,
                yield,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal cleanPrice = calculator.calculateCleanPrice(
                schedule,
                settlementDate,
                yield,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal accruedInterest = accruedCalculator.calculate(
                schedule,
                settlementDate,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal expectedCleanPrice = dirtyPrice
                .subtract(accruedInterest)
                .setScale(8, RoundingMode.HALF_EVEN);

        assertEquals(expectedCleanPrice, cleanPrice);
    }

    @Test
    void cleanPriceShouldEqualDirtyPriceWhenAccruedInterestIsZero() {

        CashFlowScheduleGenerator generator =
                new CashFlowScheduleGenerator();

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        LocalDate settlementDate = LocalDate.of(2026, 1, 1);
        BigDecimal yield = new BigDecimal("0.06");

        BigDecimal dirtyPrice = calculator.calculateDirtyPrice(
                schedule,
                settlementDate,
                yield,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal cleanPrice = calculator.calculateCleanPrice(
                schedule,
                settlementDate,
                yield,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(dirtyPrice, cleanPrice);
    }

    @Test
    void zeroRateCurveShouldCalculateCorrectDirtyPrice() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1.0"),
                        new BigDecimal("0.05")
                ),
                new ZeroRatePoint(
                        new BigDecimal("2.0"),
                        new BigDecimal("0.05")
                )
        ));

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                curve,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal expectedPrice = new BigDecimal("979.08009174");

        assertEquals(
                0,
                price.compareTo(expectedPrice)
        );
    }

    @Test
    void curvePricingShouldExcludeCashFlowsOnOrBeforeValuationDate() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        ));

        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1.0"),
                        BigDecimal.ZERO
                ),
                new ZeroRatePoint(
                        new BigDecimal("2.0"),
                        BigDecimal.ZERO
                )
        ));

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                curve,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                price.compareTo(new BigDecimal("1040.00000000"))
        );
    }

    @Test
    void curvePricingShouldRejectCashFlowsOutsideCurveRange() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                )
        ));

        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("2.0"),
                        new BigDecimal("0.05")
                ),
                new ZeroRatePoint(
                        new BigDecimal("3.0"),
                        new BigDecimal("0.06")
                )
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDirtyPrice(
                        schedule,
                        LocalDate.of(2026, 1, 1),
                        curve,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void zeroRateCurveShouldProduceUndiscountedCashFlowTotal() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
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

        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1.0"),
                        BigDecimal.ZERO
                ),
                new ZeroRatePoint(
                        new BigDecimal("2.0"),
                        BigDecimal.ZERO
                )
        ));

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                curve,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                price.compareTo(new BigDecimal("1080.00000000"))
        );
    }
}
