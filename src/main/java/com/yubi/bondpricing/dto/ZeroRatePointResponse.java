package com.yubi.bondpricing.dto;

import java.math.BigDecimal;

public record ZeroRatePointResponse(
        BigDecimal maturityInYears,
        BigDecimal zeroRate) {
}