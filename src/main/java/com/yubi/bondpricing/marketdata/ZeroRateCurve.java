
package com.yubi.bondpricing.marketdata;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

import com.yubi.bondpricing.pricing.DecimalMath;

public final class ZeroRateCurve {

    private static final int CALCULATION_SCALE = 16;

    private final List<ZeroRatePoint> points;

    public ZeroRateCurve(List<ZeroRatePoint> points) {

        Objects.requireNonNull(points, "Curve points are required");

        if (points.size() < 2) {
            throw new IllegalArgumentException(
                    "A yield curve requires at least two points"
            );
        }

        List<ZeroRatePoint> copiedPoints = List.copyOf(points);

        for (int i = 1; i < copiedPoints.size(); i++) {

            BigDecimal previousMaturity =
                    copiedPoints.get(i - 1).getMaturityInYears();

            BigDecimal currentMaturity =
                    copiedPoints.get(i).getMaturityInYears();

            if (currentMaturity.compareTo(previousMaturity) <= 0) {
                throw new IllegalArgumentException(
                        "Curve maturities must be strictly increasing"
                );
            }
        }

        this.points = copiedPoints;
    }

    public BigDecimal getZeroRate(BigDecimal maturityInYears) {

        Objects.requireNonNull(
                maturityInYears,
                "Requested maturity is required"
        );

        if (maturityInYears.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Requested maturity must be greater than zero"
            );
        }

        BigDecimal firstMaturity =
                points.get(0).getMaturityInYears();

        BigDecimal lastMaturity =
                points.get(points.size() - 1).getMaturityInYears();

        // Short-end approximation:
        // Use the first available zero rate for maturities
        // below the first market-data point.
        if (maturityInYears.compareTo(firstMaturity) < 0) {
            if (firstMaturity.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException(
                    "Requested maturity is outside the curve range"
                );
            }

            return points.get(0).getZeroRate();
        }

        // Do not extrapolate beyond the final market-data point.
        if (maturityInYears.compareTo(lastMaturity) > 0) {
            throw new IllegalArgumentException(
                    "Requested maturity is outside the curve range"
            );
        }

        for (int i = 0; i < points.size(); i++) {

            ZeroRatePoint current = points.get(i);

            if (maturityInYears.compareTo(
                    current.getMaturityInYears()) == 0) {
                return current.getZeroRate();
            }

            if (i + 1 < points.size()) {

                ZeroRatePoint next = points.get(i + 1);

                BigDecimal nextMaturity =
                        next.getMaturityInYears();

                if (maturityInYears.compareTo(nextMaturity) < 0) {

                    return interpolate(
                            maturityInYears,
                            current,
                            next
                    );
                }
            }
        }

        throw new IllegalStateException(
                "Unable to interpolate the requested maturity"
        );
    }

    private BigDecimal interpolate(
            BigDecimal requestedMaturity,
            ZeroRatePoint lower,
            ZeroRatePoint upper) {

        BigDecimal lowerMaturity =
                lower.getMaturityInYears();

        BigDecimal upperMaturity =
                upper.getMaturityInYears();

        BigDecimal lowerRate =
                lower.getZeroRate();

        BigDecimal upperRate =
                upper.getZeroRate();

        BigDecimal elapsed =
                requestedMaturity.subtract(lowerMaturity);

        BigDecimal interval =
                upperMaturity.subtract(lowerMaturity);

        BigDecimal rateDifference =
                upperRate.subtract(lowerRate);

        BigDecimal interpolationRatio = elapsed.divide(
                interval,
                CALCULATION_SCALE,
                RoundingMode.HALF_EVEN
        );

        return lowerRate.add(
                rateDifference.multiply(interpolationRatio)
        ).setScale(
                CALCULATION_SCALE,
                RoundingMode.HALF_EVEN
        );
    }

    public BigDecimal getDiscountFactor(BigDecimal maturityInYears) {

        BigDecimal zeroRate = getZeroRate(maturityInYears);

        BigDecimal exponent = zeroRate
                .multiply(maturityInYears)
                .negate();

        return DecimalMath.exp(exponent);
    }

    public List<ZeroRatePoint> getPoints() {
        return points;
    }
}
