
package com.yubi.bondpricing.convention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DayCountCalculator {

    private static final int SCALE = 16;
    private static final int INTERMEDIATE_SCALE = 32;

    public static BigDecimal yearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention) {

        if (startDate == null || endDate == null || convention == null) {
            throw new IllegalArgumentException(
                    "Dates and day-count convention are required"
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (startDate.equals(endDate)) {
             return BigDecimal.ZERO;
        }

        return switch (convention) {

            case ACT_360 -> actualDays(startDate, endDate)
                    .divide(
                            BigDecimal.valueOf(360),
                            SCALE,
                            RoundingMode.HALF_EVEN
                    );

            case ACT_365_FIXED -> actualDays(startDate, endDate)
                    .divide(
                            BigDecimal.valueOf(365),
                            SCALE,
                            RoundingMode.HALF_EVEN
                    );

            case ACT_ACT -> actualActualISDA(startDate, endDate);

            case THIRTY_360 -> thirty360US(startDate, endDate);
        };
    }

    private static BigDecimal actualDays(
            LocalDate startDate,
            LocalDate endDate) {

        return BigDecimal.valueOf(
                ChronoUnit.DAYS.between(startDate, endDate)
        );
    }

    private static BigDecimal actualActualISDA(
            LocalDate startDate,
            LocalDate endDate) {

        BigDecimal result = BigDecimal.ZERO;
        LocalDate current = startDate;

        while (current.isBefore(endDate)) {

            LocalDate nextYear = LocalDate.of(
                    current.getYear() + 1,
                    1,
                    1
            );

            LocalDate periodEnd = endDate.isBefore(nextYear)
                    ? endDate
                    : nextYear;

            long days = ChronoUnit.DAYS.between(current, periodEnd);

            int daysInYear = current.isLeapYear() ? 366 : 365;

            BigDecimal fraction = BigDecimal.valueOf(days)
                    .divide(
                            BigDecimal.valueOf(daysInYear),
                            INTERMEDIATE_SCALE,
                            RoundingMode.HALF_EVEN
                    );

            result = result.add(fraction);
            current = periodEnd;
        }

        return result.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    private static BigDecimal thirty360US(
            LocalDate startDate,
            LocalDate endDate) {

        int d1 = startDate.getDayOfMonth();
        int d2 = endDate.getDayOfMonth();

        int m1 = startDate.getMonthValue();
        int m2 = endDate.getMonthValue();

        int y1 = startDate.getYear();
        int y2 = endDate.getYear();

        boolean startIsFebruaryEnd =
                startDate.getMonthValue() == 2
                        && d1 == startDate.lengthOfMonth();

        boolean endIsFebruaryEnd =
                endDate.getMonthValue() == 2
                        && d2 == endDate.lengthOfMonth();

        // Adjust the start date if it is the last day of February.
        if (startIsFebruaryEnd) {
            d1 = 30;
        }

        // Adjust the end date when both dates are February month-end.
        if (endIsFebruaryEnd && startIsFebruaryEnd) {
            d2 = 30;
        }

        // Adjust an end date falling on the 31st.
        if (d2 == 31 && d1 >= 30) {
            d2 = 30;
        }

        // Adjust a start date falling on the 31st.
        if (d1 == 31) {
            d1 = 30;
        }

        int days = (y2 - y1) * 360
                + (m2 - m1) * 30
                + (d2 - d1);

        return BigDecimal.valueOf(days)
                .divide(
                        BigDecimal.valueOf(360),
                        SCALE,
                        RoundingMode.HALF_EVEN
                );
    }
}
