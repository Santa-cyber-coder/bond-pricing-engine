
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.cashflow.CashFlow;
import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.convention.DayCountConvention;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class AccruedInterestCalculator {

    private static final int MONEY_SCALE = 2;
    private static final int CALCULATION_SCALE = 16;

    /**
     * Calculates accrued interest as of the settlement date.
     *
     * Assumption:
     * Interest accrues linearly within each coupon period.
     */
    public BigDecimal calculate(
            CashFlowSchedule schedule,
            LocalDate settlementDate,
            DayCountConvention convention) {

        Objects.requireNonNull(schedule, "Schedule is required");
        Objects.requireNonNull(settlementDate, "Settlement date is required");
        Objects.requireNonNull(convention, "Convention is required");

        for (CashFlow cashFlow : schedule.getCashFlows()) {

            // Ignore coupons already paid on or before settlement.
            if (!cashFlow.getPaymentDate().isAfter(settlementDate)) {
                continue;
            }

            if (!cashFlow.hasAccrualPeriod()) {
                throw new IllegalArgumentException(
                        "Future cash flow is missing accrual dates"
                );
            }

            LocalDate accrualStart = cashFlow.getAccrualStartDate();
            LocalDate accrualEnd = cashFlow.getAccrualEndDate();

            // Settlement before this coupon period starts.
            if (settlementDate.isBefore(accrualStart)) {
                return BigDecimal.ZERO.setScale(MONEY_SCALE);
            }

            // Settlement at the beginning of the period.
            if (settlementDate.equals(accrualStart)) {
                return BigDecimal.ZERO.setScale(MONEY_SCALE);
            }

            // Settlement must fall inside the accrual period.
            if (settlementDate.isBefore(accrualEnd)) {

                BigDecimal accruedYearFraction =
                        DayCountCalculator.yearFraction(
                                accrualStart,
                                settlementDate,
                                convention
                        );

                BigDecimal fullYearFraction =
                        DayCountCalculator.yearFraction(
                                accrualStart,
                                accrualEnd,
                                convention
                        );

                BigDecimal accruedInterest =
                        cashFlow.getCouponAmount()
                                .multiply(accruedYearFraction)
                                .divide(
                                        fullYearFraction,
                                        CALCULATION_SCALE,
                                        RoundingMode.HALF_EVEN
                                );

                return accruedInterest.setScale(
                        MONEY_SCALE,
                        RoundingMode.HALF_EVEN
                );
            }
        }

        // No active accrual period exists on the settlement date.
        return BigDecimal.ZERO.setScale(MONEY_SCALE);
    }
}
