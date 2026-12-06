
package com.yubi.bondpricing.pricing;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class DecimalMath {

    private static final MathContext MC =
            new MathContext(34, RoundingMode.HALF_EVEN);

    private static final BigDecimal TWO = BigDecimal.valueOf(2);
    private static final BigDecimal ONE = BigDecimal.ONE;

    private DecimalMath() {
    }

    /**
     * Calculates base raised to a fractional exponent.
     * Requires base > 0.
     */
    public static BigDecimal pow(
            BigDecimal base,
            BigDecimal exponent) {

        if (base == null || exponent == null) {
            throw new IllegalArgumentException(
                    "Base and exponent are required"
            );
        }

        if (base.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Base must be positive"
            );
        }

        if (exponent.signum() == 0) {
            return ONE;
        }

        if (base.compareTo(ONE) == 0) {
            return ONE;
        }

        BigDecimal logarithm = ln(base);
        BigDecimal argument = logarithm.multiply(exponent, MC);

        return exp(argument);
    }

    /**
     * Natural logarithm using range reduction and an atanh series.
     */
    private static BigDecimal ln(BigDecimal value) {

        BigDecimal x = value;
        int powersOfTwo = 0;

        BigDecimal sqrtTwo = new BigDecimal(
                "1.414213562373095048801688724209698"
        );

        BigDecimal sqrtHalf = ONE.divide(sqrtTwo, MC);

        while (x.compareTo(sqrtTwo) > 0) {
            x = x.divide(TWO, MC);
            powersOfTwo++;
        }

        while (x.compareTo(sqrtHalf) < 0) {
            x = x.multiply(TWO, MC);
            powersOfTwo--;
        }

        BigDecimal z = x.subtract(ONE, MC)
                .divide(x.add(ONE, MC), MC);

        BigDecimal zSquared = z.multiply(z, MC);
        BigDecimal term = z;
        BigDecimal sum = term;

        for (int n = 3; n < 10000; n += 2) {
            term = term.multiply(zSquared, MC);

            BigDecimal addition = term.divide(
                    BigDecimal.valueOf(n),
                    MC
            );

            if (addition.abs().compareTo(
                    BigDecimal.ONE.scaleByPowerOfTen(-MC.getPrecision())
            ) < 0) {
                break;
            }

            sum = sum.add(addition, MC);
        }

        BigDecimal result = sum.multiply(TWO, MC);

        BigDecimal lnTwo = new BigDecimal(
                "0.6931471805599453094172321214581766"
        );

        return result.add(
                lnTwo.multiply(BigDecimal.valueOf(powersOfTwo), MC),
                MC
        );
    }

    /**
     * Calculates e raised to the supplied value.
     */
    public static BigDecimal exp(BigDecimal value) {

        if (value == null) {
            throw new IllegalArgumentException(
                    "Exponential input is required"
            );
        }

        if (value.signum() == 0) {
            return ONE;
        }

        int squarings = 0;
        BigDecimal reduced = value;

        while (reduced.abs().compareTo(new BigDecimal("0.1")) > 0) {
            reduced = reduced.divide(TWO, MC);
            squarings++;
        }

        BigDecimal sum = ONE;
        BigDecimal term = ONE;

        for (int n = 1; n < 10000; n++) {
            term = term.multiply(reduced, MC)
                    .divide(BigDecimal.valueOf(n), MC);

            sum = sum.add(term, MC);

            if (term.abs().compareTo(
                    BigDecimal.ONE.scaleByPowerOfTen(-MC.getPrecision())
            ) < 0) {
                break;
            }
        }

        for (int i = 0; i < squarings; i++) {
            sum = sum.multiply(sum, MC);
        }

        return sum;
    }
}
