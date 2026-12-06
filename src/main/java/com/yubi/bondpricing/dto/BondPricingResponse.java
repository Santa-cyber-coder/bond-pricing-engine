
package com.yubi.bondpricing.dto;

import java.math.BigDecimal;

public record BondPricingResponse(

        BigDecimal dirtyPrice,

        BigDecimal accruedInterest,

        BigDecimal cleanPrice,

        int numberOfPayments

) {
}
