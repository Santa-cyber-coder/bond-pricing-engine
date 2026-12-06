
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
    void shouldRejectNullExponentialInput() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DecimalMath.exp(null)
        );
    }
}
