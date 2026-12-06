package com.yubi.bondpricing.dto;

import java.math.BigDecimal;

public record BondRiskResponse(
        BigDecimal macaulayDuration,
        BigDecimal modifiedDuration,
        BigDecimal convexity
) {
}