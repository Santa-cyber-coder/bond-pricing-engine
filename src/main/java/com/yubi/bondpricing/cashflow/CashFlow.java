
package com.yubi.bondpricing.cashflow;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class CashFlow {

    private final LocalDate paymentDate;
    private final BigDecimal couponAmount;
    private final BigDecimal principalAmount;
    private final BigDecimal totalAmount;

    public CashFlow(
            LocalDate paymentDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount) {

        this.paymentDate = Objects.requireNonNull(
                paymentDate,
                "Payment date is required"
        );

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
