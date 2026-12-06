
package com.yubi.bondpricing.service;

import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.dto.BondPricingResponse;
import com.yubi.bondpricing.dto.BondRiskResponse;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPriceCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.YieldToMaturitySolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.yubi.bondpricing.dto.CurveBondPricingRequest;
import com.yubi.bondpricing.marketdata.ZeroRateCurve;
import com.yubi.bondpricing.marketdata.ZeroRatePoint;

import java.util.List;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingServiceTest {

    private BondPricingService service;

    @BeforeEach
    void setUp() {
        CashFlowScheduleGenerator scheduleGenerator =
                new CashFlowScheduleGenerator();

        BondPriceCalculator priceCalculator =
                new BondPriceCalculator();

        AccruedInterestCalculator accruedInterestCalculator =
                new AccruedInterestCalculator();

        BondRiskCalculator riskCalculator =
                new BondRiskCalculator();

        YieldToMaturitySolver yieldSolver =
                new YieldToMaturitySolver();

        service = new BondPricingService(
                scheduleGenerator,
                priceCalculator,
                accruedInterestCalculator,
                riskCalculator,
                yieldSolver
        );
    }

    @Test
    void shouldCalculateBondPriceSuccessfully() {
        BondPricingRequest request = createValidRequest();

        BondPricingResponse response = service.calculatePrice(request);

        assertNotNull(response);
        assertTrue(response.dirtyPrice().signum() > 0);
        assertTrue(response.accruedInterest().signum() >= 0);
        assertTrue(response.cleanPrice().signum() > 0);

        assertEquals(4, response.numberOfPayments());

        assertEquals(
                0,
                response.dirtyPrice()
                        .subtract(response.accruedInterest())
                        .compareTo(response.cleanPrice())
        );
    }

    @Test
    void shouldCalculateBondRiskSuccessfully() {
        BondRiskResponse response =
                service.calculateRisk(createValidRequest());

        assertNotNull(response);
        assertTrue(response.macaulayDuration().signum() > 0);
        assertTrue(response.modifiedDuration().signum() > 0);
        assertTrue(response.convexity().signum() > 0);
    }

    @Test
    void shouldRejectValuationDateBeforeIssueDate() {
        BondPricingRequest request = new BondPricingRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2024, 12, 31),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                new BigDecimal("0.07"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculatePrice(request)
        );
    }

    @Test
    void shouldRejectValuationDateOnMaturityDate() {
        BondPricingRequest request = new BondPricingRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                new BigDecimal("0.07"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculatePrice(request)
        );
    }

    private BondPricingRequest createValidRequest() {
        return new BondPricingRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2026, 4, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                new BigDecimal("0.07"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );
    }
    @Test
void shouldCalculateBondPriceUsingZeroRateCurve() {

    CurveBondPricingRequest request = new CurveBondPricingRequest(
            LocalDate.of(2024, 11, 27),
            LocalDate.of(2031, 11, 27),
            LocalDate.of(2026, 11, 27),
            new BigDecimal("1000.00"),
            new BigDecimal("0.05"),
            CouponFrequency.ANNUAL,
            DayCountConvention.ACT_ACT
    );

    ZeroRateCurve curve = new ZeroRateCurve(List.of(
            new ZeroRatePoint(
                    new BigDecimal("1.0"),
                    new BigDecimal("0.046")
            ),
            new ZeroRatePoint(
                    new BigDecimal("30.0"),
                    new BigDecimal("0.055")
            )
    ));

    BondPricingResponse response =
            service.calculateCurvePrice(request, curve);

    assertNotNull(response);
    assertTrue(response.dirtyPrice().signum() > 0);
    assertTrue(response.cleanPrice().signum() > 0);

    assertEquals(7, response.numberOfPayments());

    assertEquals(
            0,
            response.dirtyPrice()
                    .subtract(response.accruedInterest())
                    .compareTo(response.cleanPrice())
    );
}
@Test
void shouldRejectNullCurveForCurvePricing() {
        CurveBondPricingRequest request = new CurveBondPricingRequest(
            LocalDate.of(2024, 11, 27),
            LocalDate.of(2031, 11, 27),
            LocalDate.of(2026, 11, 27),
            new BigDecimal("1000.00"),
            new BigDecimal("0.05"),
            CouponFrequency.ANNUAL,
            DayCountConvention.ACT_ACT
        );

        assertThrows(
            NullPointerException.class,
            () -> service.calculateCurvePrice(request, null)
        );
}
}
