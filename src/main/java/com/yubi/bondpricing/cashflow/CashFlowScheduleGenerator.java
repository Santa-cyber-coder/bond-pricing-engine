
package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.convention.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CashFlowScheduleGenerator {

    private static final int MONEY_SCALE = 2;

    public CashFlowSchedule generate(
            LocalDate issueDate,
            LocalDate maturityDate,
            BigDecimal faceValue,
            BigDecimal couponRate,
            CouponFrequency frequency,
            DayCountConvention convention) {

        validateInputs(
                issueDate,
                maturityDate,
                faceValue,
                couponRate,
                frequency,
                convention
        );

        // Generate regular coupon dates backwards from maturity.
        List<LocalDate> paymentDates = generatePaymentDates(
                issueDate,
                maturityDate,
                frequency
        );

        List<CashFlow> cashFlows = new ArrayList<>();

        LocalDate accrualStartDate = issueDate;

        for (LocalDate paymentDate : paymentDates) {

            // Calculate the year fraction for this coupon period.
            BigDecimal yearFraction = DayCountCalculator.yearFraction(
                    accrualStartDate,
                    paymentDate,
                    convention
            );

            // Coupon = Face Value × Coupon Rate × Year Fraction.
            BigDecimal couponAmount = faceValue
                    .multiply(couponRate)
                    .multiply(yearFraction)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_EVEN);

            // Repay principal only on the maturity date.
            BigDecimal principalAmount = paymentDate.equals(maturityDate)
                    ? faceValue.setScale(
                            MONEY_SCALE,
                            RoundingMode.HALF_EVEN
                    )
                    : BigDecimal.ZERO.setScale(MONEY_SCALE);

            cashFlows.add(
                    new CashFlow(
                            paymentDate,
                            accrualStartDate,
                            paymentDate,
                            couponAmount,
                            principalAmount
                    )
            );

            // The next coupon period starts where this one ended.
            accrualStartDate = paymentDate;
        }

        return new CashFlowSchedule(cashFlows);
    }

    private List<LocalDate> generatePaymentDates(
            LocalDate issueDate,
            LocalDate maturityDate,
            CouponFrequency frequency) {

        List<LocalDate> paymentDates = new ArrayList<>();

        int monthsPerPeriod = frequency.getMonthsPerPeriod();

        // Maturity is always the final payment date.
        paymentDates.add(maturityDate);

        long periodsBack = 1;

        while (true) {

            long monthsBack = Math.multiplyExact(
                    periodsBack,
                    (long) monthsPerPeriod
            );

            // Calculate each date from maturity to avoid date drift.
            LocalDate candidateDate = maturityDate.minusMonths(monthsBack);

            if (!candidateDate.isAfter(issueDate)) {
                break;
            }

            paymentDates.add(candidateDate);
            periodsBack++;
        }

        // Convert backwards-generated dates into chronological order.
        Collections.reverse(paymentDates);

        return paymentDates;
    }

    private void validateInputs(
            LocalDate issueDate,
            LocalDate maturityDate,
            BigDecimal faceValue,
            BigDecimal couponRate,
            CouponFrequency frequency,
            DayCountConvention convention) {

        Objects.requireNonNull(issueDate, "Issue date is required");
        Objects.requireNonNull(maturityDate, "Maturity date is required");
        Objects.requireNonNull(faceValue, "Face value is required");
        Objects.requireNonNull(couponRate, "Coupon rate is required");
        Objects.requireNonNull(frequency, "Coupon frequency is required");
        Objects.requireNonNull(convention, "Day-count convention is required");

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date"
            );
        }

        if (faceValue.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Face value must be positive"
            );
        }

        if (couponRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Coupon rate cannot be negative"
            );
        }
    }
}
