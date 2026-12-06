
package com.yubi.bondpricing.convention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

        BigDecimal expected = new BigDecimal("181")
                .divide(new BigDecimal("360"), 16, RoundingMode.HALF_EVEN);

        assertEquals(expected, result);
    }

    @Test
    void shouldCalculateActual365Fixed() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(new BigDecimal("1.0000000000000000"), result);
    }

    @Test
    void shouldUse365DenominatorFor366DayLeapYear() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                new BigDecimal("1.0027397260273973"),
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
    void shouldRejectNullStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DayCountCalculator.yearFraction(
                        null,
                        LocalDate.of(2026, 7, 1),
                        DayCountConvention.ACT_360
                )
        );
    }

    @Test
    void shouldRejectNullEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DayCountCalculator.yearFraction(
                        LocalDate.of(2026, 1, 1),
                        null,
                        DayCountConvention.ACT_360
                )
        );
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
    void shouldCalculateActualActualAcrossLeapYear() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2023, 12, 31),
                LocalDate.of(2024, 1, 2),
                DayCountConvention.ACT_ACT
        );

        assertEquals(
                new BigDecimal("0.0054719664645557"),
                result
        );
    }

    @Test
    void shouldCalculateFullLeapYearAsOneYearUnderActualActual() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACT_ACT
        );

        assertEquals(
                new BigDecimal("1.0000000000000000"),
                result
        );
    }

    @Test
    void shouldHandleFebruaryMonthEndInThirty360US() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2024, 3, 31),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("0.0833333333333333"), result);
    }

    @Test
    void shouldAdjust31stDayInThirty360US() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 3, 31),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("0.1666666666666667"), result);
    }

    @Test
    void shouldHandleJanuary31ToFebruaryMonthEnd() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 2, 28),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("0.0777777777777778"), result);
    }

    @Test
    void shouldHandleNonLeapYearFebruaryMonthEnd() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2026, 3, 31),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("0.0833333333333333"), result);
    }

    @Test
    void shouldHandleFebruaryMonthEndsAcrossConsecutiveYears() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2025, 2, 28),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("1.0000000000000000"), result);
    }

    @Test
    void shouldHandleJanuary30ToMarch31() {
        BigDecimal result = DayCountCalculator.yearFraction(
                LocalDate.of(2026, 1, 30),
                LocalDate.of(2026, 3, 31),
                DayCountConvention.THIRTY_360
        );

        assertEquals(new BigDecimal("0.1666666666666667"), result);
    }
}
