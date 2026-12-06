
package com.yubi.bondpricing.model;

import com.yubi.bondpricing.cashflow.CouponFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bond {

    private final String bondId;
    private final BigDecimal faceValue;
    private final BigDecimal couponRate;
    private final CouponFrequency frequency;
    private final LocalDate issueDate;
    private final LocalDate maturityDate;

    public Bond(
            String bondId,
            BigDecimal faceValue,
            BigDecimal couponRate,
            CouponFrequency frequency,
            LocalDate issueDate,
            LocalDate maturityDate) {

        this.bondId = bondId;
        this.faceValue = faceValue;
        this.couponRate = couponRate;
        this.frequency = frequency;
        this.issueDate = issueDate;
        this.maturityDate = maturityDate;

        validate();
    }

    public String getBondId() {
        return bondId;
    }

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public BigDecimal getCouponRate() {
        return couponRate;
    }

    public CouponFrequency getFrequency() {
        return frequency;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void validate() {

        if (bondId == null || bondId.isBlank()) {
            throw new IllegalArgumentException(
                    "Bond ID cannot be empty"
            );
        }

        if (faceValue == null ||
                faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Face value must be greater than zero"
            );
        }

        if (couponRate == null ||
                couponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Coupon rate cannot be negative or null"
            );
        }

        if (frequency == null) {
            throw new IllegalArgumentException(
                    "Coupon frequency is required"
            );
        }

        if (issueDate == null) {
            throw new IllegalArgumentException(
                    "Issue date is required"
            );
        }

        if (maturityDate == null) {
            throw new IllegalArgumentException(
                    "Maturity date is required"
            );
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date"
            );
        }
    }
}
