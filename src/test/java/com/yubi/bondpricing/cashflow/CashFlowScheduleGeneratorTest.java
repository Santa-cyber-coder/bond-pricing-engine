
package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.convention.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleGeneratorTest {

    private final CashFlowScheduleGenerator generator =
            new CashFlowScheduleGenerator();

    private final BigDecimal faceValue = new BigDecimal("1000");
    private final BigDecimal couponRate = new BigDecimal("0.08");
    
    @Test
    void shouldGenerateRegularSemiannualCashFlows() {
        CashFlowSchedule schedule = generator.generate(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1),
            faceValue,
            couponRate,
            CouponFrequency.SEMIANNUAL,
            DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        assertEquals(
            new BigDecimal("39.67"),
            schedule.getCashFlows().get(0).getCouponAmount()
        );

        assertEquals(
            new BigDecimal("40.33"),
            schedule.getCashFlows().get(1).getCouponAmount()
        );
    }


    @Test
    void shouldRepayPrincipalOnlyAtMaturity() {

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                new BigDecimal("0.00"),
                schedule.getCashFlows().get(0).getPrincipalAmount()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                schedule.getCashFlows().get(1).getPrincipalAmount()
        );
    }

    @Test
    void shouldGenerateShortFirstStubPeriod() {

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        // First payment is after a shorter-than-six-month accrual period.
        BigDecimal firstCoupon =
                schedule.getCashFlows().get(0).getCouponAmount();

        assertTrue(firstCoupon.compareTo(new BigDecimal("40.00")) < 0);
        assertTrue(firstCoupon.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldGenerateZeroCouponBondCashFlows() {

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                BigDecimal.ZERO,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        for (CashFlow cashFlow : schedule.getCashFlows()) {
            assertEquals(
                    new BigDecimal("0.00"),
                    cashFlow.getCouponAmount()
            );
        }

        assertEquals(
                new BigDecimal("1000.00"),
                schedule.getCashFlows()
                        .get(1)
                        .getPrincipalAmount()
        );
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2026, 1, 1),
                        faceValue,
                        couponRate,
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectZeroFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        couponRate,
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue,
                        new BigDecimal("-0.01"),
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectNullCouponFrequency() {

        assertThrows(
                NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue,
                        couponRate,
                        null,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }
}
