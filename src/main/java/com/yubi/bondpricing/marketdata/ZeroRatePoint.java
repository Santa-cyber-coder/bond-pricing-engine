
package com.yubi.bondpricing.marketdata;

import java.math.BigDecimal;
import java.util.Objects;

public final class ZeroRatePoint {

    private final BigDecimal maturityInYears;
    private final BigDecimal zeroRate;

    public ZeroRatePoint(
            BigDecimal maturityInYears,
            BigDecimal zeroRate) {

        Objects.requireNonNull(
                maturityInYears,
                "Maturity is required"
        );

        Objects.requireNonNull(
                zeroRate,
                "Zero rate is required"
        );

        if (maturityInYears.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Maturity must be greater than zero"
            );
        }

        if (zeroRate.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Zero rate must be greater than -100%"
            );
        }

        this.maturityInYears = maturityInYears;
        this.zeroRate = zeroRate;
    }

    public BigDecimal getMaturityInYears() {
        return maturityInYears;
    }

    public BigDecimal getZeroRate() {
        return zeroRate;
    }
}
