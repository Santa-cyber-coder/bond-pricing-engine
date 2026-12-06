package com.yubi.bondpricing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DemandForecastRequest(

        @NotNull(message = "Baseline demand is required")
        @DecimalMin(value = "0.0", message = "Baseline demand cannot be negative")
        BigDecimal baselineDemand,

        @NotNull(message = "Baseline price is required")
        @DecimalMin(value = "0.01", message = "Baseline price must be positive")
        BigDecimal baselinePrice,

        @NotNull(message = "New price is required")
        @DecimalMin(value = "0.01", message = "New price must be positive")
        BigDecimal newPrice,

        @NotNull(message = "Elasticity is required")
        @DecimalMin(value = "0.0", message = "Elasticity cannot be negative")
        BigDecimal elasticity

) {
}