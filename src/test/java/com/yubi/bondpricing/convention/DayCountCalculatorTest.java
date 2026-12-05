
package com.yubi.bondpricing.convention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    @Test
    void shouldCalculateActual360() {

        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 7, 1),
                DayCountConvention.ACT_360
        );

        assertEquals(
                new BigDecimal("181")
                        .divide(new BigDecimal("360"), 16,
                                java.math.RoundingMode.HALF_EVEN),
                result
        );
    }

    @Test
    void shouldReturnZeroForSameDate() {

        LocalDate date = LocalDate.of(2026, 1, 1);

        BigDecimal result = DayCountCalculator.yearFraction(
                date, date, DayCountConvention.ACT_365_FIXED
        );

        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> DayCountCalculator.yearFraction(
                        LocalDate.of(2026, 7, 1),
                        LocalDate.of(2026, 1, 1),
                        DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void shouldRejectNullConvention() {

        assertThrows(
                IllegalArgumentException.class,
                () -> DayCountCalculator.yearFraction(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2026, 7, 1),
                        null
                )
        );
    }
    @Test
    void shouldHandleFebruaryMonthEndInThirty360US() {
        BigDecimal result = DayCountCalculator.yearFraction(
            LocalDate.of(2024, 2, 29),
            LocalDate.of(2024, 3, 31),
            DayCountConvention.THIRTY_360
        );

        assertEquals(
            new BigDecimal("0.0833333333333333"),
            result
        );
    }
}
