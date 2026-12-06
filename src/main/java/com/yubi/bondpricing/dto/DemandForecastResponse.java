package com.yubi.bondpricing.dto;

import java.math.BigDecimal;

public record DemandForecastResponse(
        BigDecimal forecastDemand
) {
}