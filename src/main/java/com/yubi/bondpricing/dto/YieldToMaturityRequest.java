package com.yubi.bondpricing.dto;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record YieldToMaturityRequest(

        @NotNull
        LocalDate issueDate,

        @NotNull
        LocalDate maturityDate,

        @NotNull
        LocalDate valuationDate,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal faceValue,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal couponRate,

        @NotNull
        @DecimalMin("0.00000001")
        BigDecimal marketDirtyPrice,

        @NotNull
        CouponFrequency frequency,

        @NotNull
        DayCountConvention convention

) {
}