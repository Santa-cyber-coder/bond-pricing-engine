
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.marketdata.ZeroRateCurve;
import com.yubi.bondpricing.marketdata.ZeroRatePoint;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPriceCalculatorInvariantTest {

    private final BondPriceCalculator calculator =
            new BondPriceCalculator();

    @Test
    void doublingAllCashFlowsShouldDoubleFlatYieldPrice() {

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        CashFlowSchedule originalSchedule = new CashFlowSchedule(List.of(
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

        CashFlowSchedule doubledSchedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("80.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("80.00"),
                        new BigDecimal("2000.00")
                )
        ));

        BigDecimal originalPrice = calculator.calculateDirtyPrice(
                originalSchedule,
                valuationDate,
                new BigDecimal("0.05"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal doubledPrice = calculator.calculateDirtyPrice(
                doubledSchedule,
                valuationDate,
                new BigDecimal("0.05"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                doubledPrice.compareTo(originalPrice.multiply(
                        new BigDecimal("2")
                )),
                "Doubling cash flows should double the bond price"
        );
    }

    @Test
    void zeroCouponBondShouldEqualDiscountedPrincipal() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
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

        BigDecimal expectedPrice =
                new BigDecimal("1000.00")
                        .divide(
                                new BigDecimal("1.05"),
                                8,
                                java.math.RoundingMode.HALF_EVEN
                        );

        assertEquals(
                0,
                price.compareTo(expectedPrice),
                "A zero-coupon bond should be valued as discounted principal"
        );
    }

    @Test
    void validNegativeYieldShouldBeAccepted() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        ));

        BigDecimal price = calculator.calculateDirtyPrice(
                schedule,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("-0.02"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertTrue(
                price.compareTo(new BigDecimal("1040.00")) > 0,
                "A valid negative yield should increase the present value"
        );
    }

    @Test
    void doublingCashFlowsShouldDoubleZeroCurvePrice() {

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        CashFlowSchedule originalSchedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        ));

        CashFlowSchedule doubledSchedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("80.00"),
                        new BigDecimal("2000.00")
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

        BigDecimal originalPrice = calculator.calculateDirtyPrice(
                originalSchedule,
                valuationDate,
                curve,
                DayCountConvention.ACT_365_FIXED
        );

        BigDecimal doubledPrice = calculator.calculateDirtyPrice(
                doubledSchedule,
                valuationDate,
                curve,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                0,
                doubledPrice.compareTo(originalPrice.multiply(
                        new BigDecimal("2")
                )),
                "Zero-curve pricing should preserve cash-flow scaling"
        );
    }

    @Test
    void curvePricingShouldReturnZeroWhenAllCashFlowsAreInThePast() {

        CashFlowSchedule schedule = new CashFlowSchedule(List.of(
                new CashFlow(
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2025, 7, 1),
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
                        new BigDecimal("0.06")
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
                price.compareTo(BigDecimal.ZERO.setScale(8)),
                "A schedule with no future cash flows should have zero value"
        );
    }
}
