
package com.yubi.bondpricing.demand;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PriceElasticityModelTest {

    private final PriceElasticityModel model =
            new PriceElasticityModel();

    @Test
    void unchangedPriceShouldReturnBaselineDemand() {
        BigDecimal demand = model.forecastDemand(
                new BigDecimal("1000"),
                new BigDecimal("100"),
                new BigDecimal("100"),
                new BigDecimal("2")
        );

        assertEquals(
                0,
                demand.compareTo(new BigDecimal("1000.00000000"))
        );
    }

    @Test
    void priceIncreaseShouldReduceDemand() {
        BigDecimal demand = model.forecastDemand(
                new BigDecimal("1000"),
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("2")
        );

        assertEquals(
                0,
                demand.compareTo(new BigDecimal("826.44628099"))
        );
    }

    @Test
    void priceDecreaseShouldIncreaseDemand() {
        BigDecimal demand = model.forecastDemand(
                new BigDecimal("1000"),
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("2")
        );

        assertEquals(
                0,
                demand.compareTo(new BigDecimal("1234.56790123"))
        );
    }

    @Test
    void zeroElasticityShouldKeepDemandConstant() {
        BigDecimal demand = model.forecastDemand(
                new BigDecimal("1000"),
                new BigDecimal("100"),
                new BigDecimal("150"),
                BigDecimal.ZERO
        );

        assertEquals(
                0,
                demand.compareTo(new BigDecimal("1000.00000000"))
        );
    }

    @Test
    void zeroBaselineDemandShouldReturnZero() {
        BigDecimal demand = model.forecastDemand(
                BigDecimal.ZERO,
                new BigDecimal("100"),
                new BigDecimal("120"),
                new BigDecimal("2")
        );

        assertEquals(
                0,
                demand.compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void zeroPriceIncreaseWithPositiveElasticityShouldReduceDemand() {
        BigDecimal demand = model.forecastDemand(
                new BigDecimal("500"),
                new BigDecimal("100"),
                new BigDecimal("200"),
                BigDecimal.ONE
        );

        assertEquals(
                0,
                demand.compareTo(new BigDecimal("250.00000000"))
        );
    }

    @Test
    void negativeBaselineDemandShouldBeRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> model.forecastDemand(
                        new BigDecimal("-100"),
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("2")
                )
        );
    }

    @Test
    void zeroBaselinePriceShouldBeRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> model.forecastDemand(
                        new BigDecimal("1000"),
                        BigDecimal.ZERO,
                        new BigDecimal("110"),
                        new BigDecimal("2")
                )
        );
    }

    @Test
    void zeroNewPriceShouldBeRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> model.forecastDemand(
                        new BigDecimal("1000"),
                        new BigDecimal("100"),
                        BigDecimal.ZERO,
                        new BigDecimal("2")
                )
        );
    }

    @Test
    void negativeElasticityShouldBeRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> model.forecastDemand(
                        new BigDecimal("1000"),
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("-2")
                )
        );
    }

    @Test
    void nullInputsShouldBeRejected() {
        assertThrows(
                NullPointerException.class,
                () -> model.forecastDemand(
                        null,
                        new BigDecimal("100"),
                        new BigDecimal("110"),
                        new BigDecimal("2")
                )
        );
    }

    @Test
    void demandShouldDecreaseMonotonicallyAsPriceIncreases() {
        BigDecimal baselineDemand = new BigDecimal("1000");
        BigDecimal baselinePrice = new BigDecimal("100");
        BigDecimal elasticity = new BigDecimal("2");

        List<BigDecimal> prices = List.of(
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("120"),
                new BigDecimal("130"),
                new BigDecimal("150"),
                new BigDecimal("200")
        );

        BigDecimal previousDemand = null;

        for (BigDecimal price : prices) {
            BigDecimal currentDemand = model.forecastDemand(
                    baselineDemand,
                    baselinePrice,
                    price,
                    elasticity
            );

            assertTrue(
                    currentDemand.signum() > 0,
                    "Forecast demand should remain positive"
            );

            if (previousDemand != null) {
                assertTrue(
                        currentDemand.compareTo(previousDemand) < 0,
                        "Demand should decrease as price increases"
                );
            }

            previousDemand = currentDemand;
        }
    }
}
