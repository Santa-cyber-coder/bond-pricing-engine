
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingServiceTest {

    private BondPricingService service;

    @BeforeEach
    void setUp() {
        service = new BondPricingService(
                new CashFlowScheduleGenerator(),
                new BondPriceCalculator(),
                new AccruedInterestCalculator(),
                new BondRiskCalculator()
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
}
