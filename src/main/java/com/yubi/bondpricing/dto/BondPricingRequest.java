
package com.yubi.bondpricing.dto;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BondPricingRequest(

        @NotNull(message = "Issue date is required")
        LocalDate issueDate,

        @NotNull(message = "Maturity date is required")
        LocalDate maturityDate,

        @NotNull(message = "Valuation date is required")
        LocalDate valuationDate,

        @NotNull(message = "Face value is required")
        @DecimalMin(value = "0.01", message = "Face value must be positive")
        BigDecimal faceValue,

        @NotNull(message = "Coupon rate is required")
        @DecimalMin(value = "0.0", message = "Coupon rate cannot be negative")
        BigDecimal couponRate,

        @NotNull(message = "Annual yield is required")
        BigDecimal annualYield,

        @NotNull(message = "Coupon frequency is required")
        CouponFrequency frequency,

        @NotNull(message = "Day-count convention is required")
        DayCountConvention convention

) {
}
