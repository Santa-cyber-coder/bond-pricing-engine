
package com.yubi.bondpricing.pricing;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DecimalMathTest {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.000000000001");

    private void assertClose(
            BigDecimal actual,
            BigDecimal expected) {

        BigDecimal error = actual.subtract(expected).abs();

        assertTrue(
                error.compareTo(TOLERANCE) < 0,
                "Expected " + expected + " but got " + actual
        );
    }

    @Test
    void shouldReturnOneForZeroExponent() {
        assertEquals(
                0,
                DecimalMath.pow(
                        new BigDecimal("5"),
                        BigDecimal.ZERO
                ).compareTo(BigDecimal.ONE)
        );
    }

    @Test
    void shouldReturnOneForBaseOne() {
        assertEquals(
                0,
                DecimalMath.pow(
                        BigDecimal.ONE,
                        new BigDecimal("25")
                ).compareTo(BigDecimal.ONE)
        );
    }

    @Test
    void shouldCalculateFractionalPower() {
        assertClose(
                DecimalMath.pow(
                        new BigDecimal("4"),
                        new BigDecimal("0.5")
                ),
                new BigDecimal("2")
        );
    }

    @Test
    void shouldCalculateSquareRootOfNine() {
        assertClose(
                DecimalMath.pow(
                        new BigDecimal("9"),
                        new BigDecimal("0.5")
                ),
                new BigDecimal("3")
        );
    }

    @Test
    void shouldCalculateFractionalPowerForBaseBelowOne() {
        assertClose(
                DecimalMath.pow(
                        new BigDecimal("0.25"),
                        new BigDecimal("0.5")
                ),
                new BigDecimal("0.5")
        );
    }

    @Test
    void shouldCalculateNegativeExponent() {
        assertClose(
                DecimalMath.pow(
                        new BigDecimal("2"),
                        new BigDecimal("-3")
                ),
                new BigDecimal("0.125")
        );
    }

    @Test
    void shouldRejectNonPositiveBase() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(
                        BigDecimal.ZERO,
                        BigDecimal.ONE
                )
        );
    }

    @Test
    void shouldRejectNegativeBase() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(
                        new BigDecimal("-2"),
                        new BigDecimal("0.5")
                )
        );
    }

    @Test
    void shouldRejectNullPowerArguments() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(null, BigDecimal.ONE)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.pow(BigDecimal.ONE, null)
        );
    }

    @Test
    void shouldCalculateExponentialOfZero() {
        assertEquals(
                0,
                DecimalMath.exp(BigDecimal.ZERO)
                        .compareTo(BigDecimal.ONE)
        );
    }

    @Test
    void shouldCalculateExponentialOfOne() {
        assertClose(
                DecimalMath.exp(BigDecimal.ONE),
                new BigDecimal("2.71828182845904523536")
        );
    }

    @Test
    void shouldCalculateExponentialOfNegativeOne() {
        assertClose(
                DecimalMath.exp(new BigDecimal("-1")),
                new BigDecimal("0.36787944117144232160")
        );
    }

    @Test
    void shouldCalculateExponentialOfTen() {
        assertClose(
                DecimalMath.exp(new BigDecimal("10")),
                new BigDecimal("22026.465794806716516957900645284")
        );
    }

    @Test
    void shouldCalculateExponentialOfNegativeTen() {
        assertClose(
                DecimalMath.exp(new BigDecimal("-10")),
                new BigDecimal("0.000045399929762484851535591515560")
        );
    }

    @Test
    void shouldRejectNullExponentialInput() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.exp(null)
        );
    }
}
