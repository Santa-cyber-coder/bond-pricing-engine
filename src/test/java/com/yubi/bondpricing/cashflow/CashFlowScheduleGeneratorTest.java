
package com.yubi.bondpricing.cashflow;

import java.util.List;

import com.yubi.bondpricing.convention.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleGeneratorTest {

    private final CashFlowScheduleGenerator generator =
            new CashFlowScheduleGenerator();

    private final BigDecimal faceValue = new BigDecimal("1000");
    private final BigDecimal couponRate = new BigDecimal("0.08");

    @Test
    void shouldGenerateRegularSemiannualCashFlows() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        assertEquals(
                new BigDecimal("39.67"),
                schedule.getCashFlows().get(0).getCouponAmount()
        );

        assertEquals(
                new BigDecimal("40.33"),
                schedule.getCashFlows().get(1).getCouponAmount()
        );
    }

    @Test
    void shouldRepayPrincipalOnlyAtMaturity() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
                new BigDecimal("0.00"),
                schedule.getCashFlows().get(0).getPrincipalAmount()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                schedule.getCashFlows().get(1).getPrincipalAmount()
        );
    }

    @Test
    void shouldGenerateShortFirstStubPeriod() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        BigDecimal firstCoupon =
                schedule.getCashFlows().get(0).getCouponAmount();

        assertTrue(firstCoupon.compareTo(new BigDecimal("40.00")) < 0);
        assertTrue(firstCoupon.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldGenerateZeroCouponBondCashFlows() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue,
                BigDecimal.ZERO,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        assertEquals(2, schedule.getNumberOfPayments());

        for (CashFlow cashFlow : schedule.getCashFlows()) {
            assertEquals(
                    new BigDecimal("0.00"),
                    cashFlow.getCouponAmount()
            );
        }

        assertEquals(
                new BigDecimal("1000.00"),
                schedule.getCashFlows().get(1).getPrincipalAmount()
        );
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2026, 1, 1),
                        faceValue,
                        couponRate,
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectZeroFaceValue() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO,
                        couponRate,
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue,
                        new BigDecimal("-0.01"),
                        CouponFrequency.SEMIANNUAL,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void shouldRejectNullCouponFrequency() {
        assertThrows(
                NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue,
                        couponRate,
                        null,
                        DayCountConvention.ACT_365_FIXED
                )
        );
    }

    @Test
    void generatedCashFlowsShouldContainCorrectAccrualDates() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        List<CashFlow> cashFlows = schedule.getCashFlows();

        assertEquals(2, cashFlows.size());

        CashFlow firstPayment = cashFlows.get(0);

        assertEquals(
                LocalDate.of(2026, 1, 1),
                firstPayment.getAccrualStartDate()
        );

        assertEquals(
                LocalDate.of(2026, 7, 1),
                firstPayment.getAccrualEndDate()
        );

        assertTrue(firstPayment.hasAccrualPeriod());

        CashFlow secondPayment = cashFlows.get(1);

        assertEquals(
                LocalDate.of(2026, 7, 1),
                secondPayment.getAccrualStartDate()
        );

        assertEquals(
                LocalDate.of(2027, 1, 1),
                secondPayment.getAccrualEndDate()
        );

        assertTrue(secondPayment.hasAccrualPeriod());
    }

    @Test
    void generatedScheduleShouldSatisfyPrincipalAndDateInvariants() {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate maturityDate = LocalDate.of(2029, 1, 1);

        CashFlowSchedule schedule = generator.generate(
                issueDate,
                maturityDate,
                faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        List<CashFlow> cashFlows = schedule.getCashFlows();

        BigDecimal totalPrincipal = BigDecimal.ZERO;
        int principalPaymentCount = 0;

        LocalDate previousPaymentDate = issueDate;

        for (CashFlow cashFlow : cashFlows) {
            assertTrue(
                    cashFlow.getPaymentDate().isAfter(previousPaymentDate),
                    "Payment dates must be strictly increasing"
            );

            assertFalse(
                    cashFlow.getPaymentDate().isAfter(maturityDate),
                    "No payment may occur after maturity"
            );

            previousPaymentDate = cashFlow.getPaymentDate();

            BigDecimal principal = cashFlow.getPrincipalAmount();
            totalPrincipal = totalPrincipal.add(principal);

            if (principal.compareTo(BigDecimal.ZERO) > 0) {
                principalPaymentCount++;
            }
        }

        assertEquals(
                maturityDate,
                cashFlows.get(cashFlows.size() - 1).getPaymentDate()
        );

        assertEquals(
                1,
                principalPaymentCount,
                "Principal should be repaid in exactly one payment"
        );

        assertEquals(
                0,
                faceValue.compareTo(totalPrincipal),
                "Total principal repayments must equal face value"
        );

        assertEquals(
                0,
                faceValue.compareTo(
                        cashFlows.get(cashFlows.size() - 1)
                                .getPrincipalAmount()
                ),
                "Full principal must be repaid at maturity"
        );
    }
    @Test
    void couponAmountsShouldScaleLinearlyWithFaceValue() {
        CashFlowSchedule originalSchedule = generator.generate(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1),
            new BigDecimal("1000"),
            couponRate,
            CouponFrequency.SEMIANNUAL,
            DayCountConvention.ACT_365_FIXED
        );

        CashFlowSchedule doubledSchedule = generator.generate(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1),
            new BigDecimal("2000"),
            couponRate,
            CouponFrequency.SEMIANNUAL,
            DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
            originalSchedule.getNumberOfPayments(),
            doubledSchedule.getNumberOfPayments()
        );

        for (int i = 0; i < originalSchedule.getNumberOfPayments(); i++) {
            
            BigDecimal expectedCoupon = originalSchedule
                .getCashFlows()
                .get(i)
                .getCouponAmount()
                .multiply(new BigDecimal("2"));

            BigDecimal actualCoupon = doubledSchedule
                .getCashFlows()
                .get(i)
                .getCouponAmount();

            assertEquals(
                0,
                expectedCoupon.compareTo(actualCoupon),
                "Coupon should scale linearly with face value"
            );
        }
    }
    @Test
    void couponAmountsShouldScaleLinearlyWithCouponRateWithinRoundingTolerance() {
        CashFlowSchedule originalSchedule = generator.generate(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1),
            faceValue,
            new BigDecimal("0.04"),
            CouponFrequency.SEMIANNUAL,
            DayCountConvention.ACT_365_FIXED
        );
        
        CashFlowSchedule doubledRateSchedule = generator.generate(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2027, 1, 1),
            faceValue,
            new BigDecimal("0.08"),
            CouponFrequency.SEMIANNUAL,
            DayCountConvention.ACT_365_FIXED
        );

        assertEquals(
            originalSchedule.getNumberOfPayments(),
            doubledRateSchedule.getNumberOfPayments()
        );
        
        BigDecimal roundingTolerance = new BigDecimal("0.01");
        for (int i = 0; i < originalSchedule.getNumberOfPayments(); i++) {
            BigDecimal expectedCoupon = originalSchedule
                .getCashFlows()
                .get(i)
                .getCouponAmount()
                .multiply(new BigDecimal("2"));

            BigDecimal actualCoupon = doubledRateSchedule
                .getCashFlows()
                .get(i)
                .getCouponAmount();

            BigDecimal difference = expectedCoupon
                .subtract(actualCoupon)
                .abs();

            assertTrue(
                difference.compareTo(roundingTolerance) <= 0,
                "Coupon scaling difference exceeds rounding tolerance"
            );
        }
    }
    @Test
    void shouldGenerateCorrectPaymentCountForEveryCouponFrequency() {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate maturityDate = LocalDate.of(2029, 1, 1);

        assertEquals(
            3,
            generator.generate(
                issueDate,
                maturityDate,
                faceValue,
                couponRate,                    CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
            ).getNumberOfPayments()
        );

        assertEquals(
            6,
            generator.generate(
                issueDate,
                maturityDate,                    faceValue,
                couponRate,
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_365_FIXED
            ).getNumberOfPayments()
        );

        assertEquals(
            12,
            generator.generate(
                issueDate,
                maturityDate,                    faceValue,
                couponRate,
                CouponFrequency.QUARTERLY,
                DayCountConvention.ACT_365_FIXED
            ).getNumberOfPayments()
        );

        assertEquals(
            36,
            generator.generate(
                issueDate,
                maturityDate,                    faceValue,
                couponRate,
                CouponFrequency.MONTHLY,
                DayCountConvention.ACT_365_FIXED
            ).getNumberOfPayments()
        );
    }
    @Test
    void shouldGenerateStableDatesForEndOfMonthMaturity() {
        CashFlowSchedule schedule = generator.generate(
            LocalDate.of(2026, 1, 31),
            LocalDate.of(2027, 1, 31),
            faceValue,
            couponRate,
            CouponFrequency.QUARTERLY,
            DayCountConvention.ACT_365_FIXED
        );
        List<LocalDate> paymentDates = schedule.getCashFlows()
            .stream()
            .map(CashFlow::getPaymentDate)
            .toList();
            
            assertEquals(
                List.of(
                    LocalDate.of(2026, 4, 30),
                    LocalDate.of(2026, 7, 31),
                    LocalDate.of(2026, 10, 31),
                    LocalDate.of(2027, 1, 31)
            ),
            paymentDates
        );
    }

}
