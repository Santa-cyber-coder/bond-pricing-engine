package com.yubi.bondpricing.model;

import java.math.BigDecimal;
import java.time.LocalDate;
public class Bond {
    private String bondId;

    private BigDecimal faceValue;

    private BigDecimal couponRate;

    private int frequency;

    private LocalDate issueDate;

    private LocalDate maturityDate;

    // Constructor
    public Bond(
            String bondId,
            BigDecimal faceValue,
            BigDecimal couponRate,
            int frequency,
            LocalDate issueDate,
            LocalDate maturityDate) {

        this.bondId = bondId;
        this.faceValue = faceValue;
        this.couponRate = couponRate;
        this.frequency = frequency;
        this.issueDate = issueDate;
        this.maturityDate = maturityDate;

    }
    public String getBondId() {
        return bondId;
    }
    public void setBondId(String bondId) {
        this.bondId = bondId;
    }
    public BigDecimal getFaceValue() {
        return faceValue;
    }
    public void setFaceValue(BigDecimal faceValue) {
        this.faceValue = faceValue;
    }
    public BigDecimal getCouponRate() {
        return couponRate;
    }
    public void setCouponRate(BigDecimal couponRate) {
        this.couponRate = couponRate;
    }
    public int getFrequency() {
        return frequency;
    }
    public void setFrequency(int frequency) {
        this.frequency = frequency;
    }
    public LocalDate getIssueDate() {
        return issueDate;
    }
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    public LocalDate getMaturityDate() {
        return maturityDate;
    }
    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }
    public void validate() {
        if (bondId == null || bondId.isBlank()) {
            throw new IllegalArgumentException("Bond ID cannot be empty");
        }
        if (faceValue == null || faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Face value must be greater than zero");
        }
        if (couponRate == null || couponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon rate cannot be negative");
        }
        if (frequency <= 0) {
            throw new IllegalArgumentException("Frequency must be greater than zero");
        }
        if (issueDate == null || maturityDate == null) {
            throw new IllegalArgumentException("Issue date and maturity date are required");
        }
        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException("Maturity date must be after issue date");
        }
    }
}
