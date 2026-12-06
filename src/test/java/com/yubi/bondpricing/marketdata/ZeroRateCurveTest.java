
package com.yubi.bondpricing.marketdata;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZeroRateCurveTest {

    private ZeroRateCurve createCurve() {
        return new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1.0"),
                        new BigDecimal("0.05")
                ),
                new ZeroRatePoint(
                        new BigDecimal("2.0"),
                        new BigDecimal("0.06")
                ),
                new ZeroRatePoint(
                        new BigDecimal("3.0"),
                        new BigDecimal("0.07")
                )
        ));
    }

    @Test
    void shouldReturnExactRateAtExistingMaturity() {
        BigDecimal rate = createCurve().getZeroRate(
                new BigDecimal("2.0")
        );

        assertEquals(0, rate.compareTo(new BigDecimal("0.06")));
    }

    @Test
    void shouldInterpolateRateBetweenTwoMaturities() {
        BigDecimal rate = createCurve().getZeroRate(
                new BigDecimal("1.5")
        );

        assertEquals(0, rate.compareTo(new BigDecimal("0.055")));
    }

    @Test
    void shouldInterpolateBetweenLaterCurvePoints() {
        BigDecimal rate = createCurve().getZeroRate(
                new BigDecimal("2.5")
        );

        assertEquals(0, rate.compareTo(new BigDecimal("0.065")));
    }

    @Test
    void shouldAllowFirstAndLastMaturities() {
        ZeroRateCurve curve = createCurve();

        assertEquals(
                0,
                curve.getZeroRate(new BigDecimal("1.0"))
                        .compareTo(new BigDecimal("0.05"))
        );

        assertEquals(
                0,
                curve.getZeroRate(new BigDecimal("3.0"))
                        .compareTo(new BigDecimal("0.07"))
        );
    }

    @Test
    void shouldUseFirstAvailableRateForThreeMonthMaturity() {
        assertEquals(
                0,
                createCurve()
                        .getZeroRate(new BigDecimal("0.25"))
                        .compareTo(new BigDecimal("0.05"))
        );
    }

    @Test
    void shouldUseFirstAvailableRateForSixMonthMaturity() {
        assertEquals(
                0,
                createCurve()
                        .getZeroRate(new BigDecimal("0.5"))
                        .compareTo(new BigDecimal("0.05"))
        );
    }

    @Test
    void shouldUseFirstAvailableRateForNineMonthMaturity() {
        assertEquals(
                0,
                createCurve()
                        .getZeroRate(new BigDecimal("0.75"))
                        .compareTo(new BigDecimal("0.05"))
        );
    }

    @Test
    void shouldRejectMaturityAboveCurveRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> createCurve().getZeroRate(new BigDecimal("3.5"))
        );
    }

    @Test
    void shouldRejectZeroOrNegativeMaturity() {
        ZeroRateCurve curve = createCurve();

        assertThrows(
                IllegalArgumentException.class,
                () -> curve.getZeroRate(BigDecimal.ZERO)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> curve.getZeroRate(new BigDecimal("-0.5"))
        );
    }

    @Test
    void shouldRejectUnorderedMaturities() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ZeroRateCurve(List.of(
                        new ZeroRatePoint(
                                new BigDecimal("2"),
                                new BigDecimal("0.06")
                        ),
                        new ZeroRatePoint(
                                new BigDecimal("1"),
                                new BigDecimal("0.05")
                        )
                ))
        );
    }

    @Test
    void shouldRejectDuplicateMaturities() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ZeroRateCurve(List.of(
                        new ZeroRatePoint(
                                new BigDecimal("1"),
                                new BigDecimal("0.05")
                        ),
                        new ZeroRatePoint(
                                new BigDecimal("1"),
                                new BigDecimal("0.06")
                        )
                ))
        );
    }

    @Test
    void shouldRejectCurveWithFewerThanTwoPoints() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ZeroRateCurve(List.of(
                        new ZeroRatePoint(
                                new BigDecimal("1"),
                                new BigDecimal("0.05")
                        )
                ))
        );
    }

    @Test
    void shouldRejectNullMaturity() {
        assertThrows(
                NullPointerException.class,
                () -> createCurve().getZeroRate(null)
        );
    }

    @Test
    void shouldCalculateDiscountFactorForPositiveRate() {
        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1"),
                        new BigDecimal("0.05")
                ),
                new ZeroRatePoint(
                        new BigDecimal("3"),
                        new BigDecimal("0.05")
                )
        ));

        BigDecimal discountFactor =
                curve.getDiscountFactor(new BigDecimal("2"));

        BigDecimal expected =
                new BigDecimal("0.904837418035959573");

        assertTrue(
                discountFactor.subtract(expected).abs()
                        .compareTo(new BigDecimal("0.000000000001")) < 0
        );
    }

    @Test
    void shouldReturnOneForZeroInterestRate() {
        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1"),
                        BigDecimal.ZERO
                ),
                new ZeroRatePoint(
                        new BigDecimal("3"),
                        BigDecimal.ZERO
                )
        ));

        assertEquals(
                0,
                curve.getDiscountFactor(new BigDecimal("2"))
                        .compareTo(BigDecimal.ONE)
        );
    }

    @Test
    void shouldReturnDiscountFactorGreaterThanOneForNegativeRate() {
        ZeroRateCurve curve = new ZeroRateCurve(List.of(
                new ZeroRatePoint(
                        new BigDecimal("1"),
                        new BigDecimal("-0.02")
                ),
                new ZeroRatePoint(
                        new BigDecimal("3"),
                        new BigDecimal("-0.02")
                )
        ));

        BigDecimal discountFactor =
                curve.getDiscountFactor(new BigDecimal("2"));

        assertTrue(discountFactor.compareTo(BigDecimal.ONE) > 0);
    }

    @Test
    void shouldAcceptZeroRateBelowNegativeOneHundredPercent() {
        ZeroRatePoint point = new ZeroRatePoint(
                new BigDecimal("1"),
                new BigDecimal("-1.05")
        );

        assertEquals(
                0,
                point.getZeroRate().compareTo(
                        new BigDecimal("-1.05")
                )
        );
    }
}
