
package com.yubi.bondpricing.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class CashFlow {

    private final LocalDate paymentDate;
    private final LocalDate accrualStartDate;
    private final LocalDate accrualEndDate;

    private final BigDecimal couponAmount;
    private final BigDecimal principalAmount;
    private final BigDecimal totalAmount;

    /**
     * Constructor for manually supplied cash flows.
     *
     * Accrual dates are unavailable through this constructor.
     * Use the five-argument constructor when accrual information
     * is required.
     */
    public CashFlow(
            LocalDate paymentDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount) {

        this(
                paymentDate,
                null,
                null,
                couponAmount,
                principalAmount
        );
    }

    /**
     * Constructor for cash flows with an explicit accrual period.
     */
    public CashFlow(
            LocalDate paymentDate,
            LocalDate accrualStartDate,
            LocalDate accrualEndDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount) {

        this.paymentDate = Objects.requireNonNull(
                paymentDate,
                "Payment date is required"
        );

        if ((accrualStartDate == null) != (accrualEndDate == null)) {
            throw new IllegalArgumentException(
                    "Both accrual dates must be provided together"
            );
        }

        if (accrualStartDate != null) {

            if (!accrualEndDate.isAfter(accrualStartDate)) {
                throw new IllegalArgumentException(
                        "Accrual end date must be after accrual start date"
                );
            }

            if (paymentDate.isBefore(accrualEndDate)) {
                throw new IllegalArgumentException(
                        "Payment date cannot be before accrual end date"
                );
            }
        }

        this.accrualStartDate = accrualStartDate;
        this.accrualEndDate = accrualEndDate;

        this.couponAmount = validateAmount(
                couponAmount,
                "Coupon amount"
        );

        this.principalAmount = validateAmount(
                principalAmount,
                "Principal amount"
        );

        this.totalAmount = this.couponAmount.add(this.principalAmount);
    }

    private BigDecimal validateAmount(
            BigDecimal amount,
            String fieldName) {

        Objects.requireNonNull(amount, fieldName + " is required");

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative"
            );
        }

        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public LocalDate getAccrualStartDate() {
        return accrualStartDate;
    }

    public LocalDate getAccrualEndDate() {
        return accrualEndDate;
    }

    public boolean hasAccrualPeriod() {
        return accrualStartDate != null && accrualEndDate != null;
    }

    public BigDecimal getCouponAmount() {
        return couponAmount;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
