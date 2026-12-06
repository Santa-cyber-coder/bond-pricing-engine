
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.*;
import com.yubi.bondpricing.convention.DayCountConvention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccruedInterestCalculatorTest {

    private final AccruedInterestCalculator calculator =
            new AccruedInterestCalculator();

    private final CashFlowScheduleGenerator generator =
            new CashFlowScheduleGenerator();

    private CashFlowSchedule createSchedule() {
        return generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );
    }

    @Test
    void accruedInterestShouldBeZeroAtBeginningOfCouponPeriod() {

        BigDecimal result = calculator.calculate(
                createSchedule(),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void accruedInterestShouldBeCalculatedForMidPeriodSettlement() {

        BigDecimal result = calculator.calculate(
                createSchedule(),
                LocalDate.of(2026, 4, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("19.73"), result);
    }

    @Test
    void accruedInterestShouldBeZeroOnCouponPaymentDate() {

        BigDecimal result = calculator.calculate(
                createSchedule(),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void accruedInterestShouldBeZeroBeforeFirstAccrualPeriod() {

        BigDecimal result = calculator.calculate(
                createSchedule(),
                LocalDate.of(2025, 12, 31),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void accruedInterestShouldBeZeroAfterMaturity() {

        BigDecimal result = calculator.calculate(
                createSchedule(),
                LocalDate.of(2027, 1, 2),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldRejectCashFlowWithoutAccrualDates() {

        CashFlowSchedule schedule = new CashFlowSchedule(
                List.of(
                        new CashFlow(
                                LocalDate.of(2027, 1, 1),
                                new BigDecimal("40.00"),
                                BigDecimal.ZERO
                        )
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        schedule,
                        LocalDate.of(2026, 6, 1),
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectNullSchedule() {

        assertThrows(
                NullPointerException.class,
                () -> calculator.calculate(
                        null,
                        LocalDate.of(2026, 4, 1),
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }
}
