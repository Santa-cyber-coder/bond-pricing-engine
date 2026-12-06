
package com.yubi.bondpricing.demand;

import com.yubi.bondpricing.pricing.DecimalMath;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

public final class PriceElasticityModel {

    private static final MathContext MC =
            new MathContext(34, RoundingMode.HALF_EVEN);

    private static final int RESULT_SCALE = 8;

    /**
     * Estimates demand using a constant price elasticity model.
     *
     * Q(P) = Q0 * (P / P0)^(-elasticity)
     *
     * Elasticity is supplied as a non-negative magnitude.
     */
    public BigDecimal forecastDemand(
            BigDecimal baselineDemand,
            BigDecimal baselinePrice,
            BigDecimal newPrice,
            BigDecimal elasticity) {

        Objects.requireNonNull(
                baselineDemand, "Baseline demand is required");

        Objects.requireNonNull(
                baselinePrice, "Baseline price is required");

        Objects.requireNonNull(
                newPrice, "New price is required");

        Objects.requireNonNull(
                elasticity, "Price elasticity is required");

        if (baselineDemand.signum() < 0) {
            throw new IllegalArgumentException(
                    "Baseline demand cannot be negative");
        }

        if (baselinePrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Baseline price must be greater than zero");
        }

        if (newPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "New price must be greater than zero");
        }

        if (elasticity.signum() < 0) {
            throw new IllegalArgumentException(
                    "Elasticity cannot be negative");
        }

        if (baselineDemand.signum() == 0) {
            return BigDecimal.ZERO.setScale(RESULT_SCALE);
        }

        if (elasticity.signum() == 0) {
            return baselineDemand.setScale(
                    RESULT_SCALE,
                    RoundingMode.HALF_EVEN
            );
        }

        BigDecimal priceRatio = newPrice.divide(
                baselinePrice,
                MC
        );

        BigDecimal exponent = elasticity.negate();

        BigDecimal demandMultiplier =
                DecimalMath.pow(priceRatio, exponent);

        return baselineDemand
                .multiply(demandMultiplier, MC)
                .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN);
    }
}
