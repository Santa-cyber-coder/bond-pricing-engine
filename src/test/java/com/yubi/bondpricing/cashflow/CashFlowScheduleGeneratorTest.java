
package com.yubi.bondpricing.cashflow;

import com.yubi.bondpricing.convention.DayCountConvention;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleGeneratorTest {

    private final CashFlowScheduleGenerator generator =
            new CashFlowScheduleGenerator();

    private final BigDecimal faceValue = new BigDecimal("1000");
    private final BigDecimal couponRate = new BigDecimal("0.08");

    private static final DayCountConvention ACT_365 =
            DayCountConvention.ACT_365_FIXED;

    @Test
    void shouldGenerateRegularSemiannualCashFlows() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        assertEquals(2, schedule.getNumberOfPayments());
        assertEquals(new BigDecimal("39.67"),
                schedule.getCashFlows().get(0).getCouponAmount());
        assertEquals(new BigDecimal("40.33"),
                schedule.getCashFlows().get(1).getCouponAmount());
    }

    @Test
    void shouldRepayPrincipalOnlyAtMaturity() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        assertEquals(new BigDecimal("0.00"),
                schedule.getCashFlows().get(0).getPrincipalAmount());
        assertEquals(new BigDecimal("1000.00"),
                schedule.getCashFlows().get(1).getPrincipalAmount());
    }

    @Test
    void shouldGenerateShortFirstStubPeriod() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        assertEquals(2, schedule.getNumberOfPayments());

        CashFlow first = schedule.getCashFlows().get(0);

        assertEquals(LocalDate.of(2026, 2, 1),
                first.getAccrualStartDate());
        assertEquals(LocalDate.of(2026, 7, 1),
                first.getPaymentDate());
        assertTrue(first.getCouponAmount().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(first.getCouponAmount().compareTo(
                new BigDecimal("40.00")) < 0);
    }

    @Test
    void shouldGenerateZeroCouponBondCashFlows() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, BigDecimal.ZERO,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        assertEquals(2, schedule.getNumberOfPayments());

        for (CashFlow cashFlow : schedule.getCashFlows()) {
            assertEquals(new BigDecimal("0.00"),
                    cashFlow.getCouponAmount());
        }

        assertEquals(new BigDecimal("1000.00"),
                schedule.getCashFlows().get(1).getPrincipalAmount());
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2026, 1, 1),
                        faceValue, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectMaturityDateEqualToIssueDate() {
        LocalDate date = LocalDate.of(2026, 1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(
                        date, date, faceValue, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectZeroFaceValue() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        BigDecimal.ZERO, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNegativeFaceValue() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("-1000"), couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNegativeCouponRate() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue, new BigDecimal("-0.01"),
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNullIssueDate() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        null, LocalDate.of(2027, 1, 1),
                        faceValue, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNullMaturityDate() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1), null,
                        faceValue, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNullFaceValue() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        null, couponRate,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNullCouponRate() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue, null,
                        CouponFrequency.SEMIANNUAL, ACT_365
                ));
    }

    @Test
    void shouldRejectNullCouponFrequency() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue, couponRate, null, ACT_365
                ));
    }

    @Test
    void shouldRejectNullDayCountConvention() {
        assertThrows(NullPointerException.class,
                () -> generator.generate(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2027, 1, 1),
                        faceValue, couponRate,
                        CouponFrequency.SEMIANNUAL, null
                ));
    }

    @Test
    void generatedCashFlowsShouldContainCorrectAccrualDates() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        List<CashFlow> cashFlows = schedule.getCashFlows();

        assertEquals(2, cashFlows.size());

        assertEquals(LocalDate.of(2026, 1, 1),
                cashFlows.get(0).getAccrualStartDate());
        assertEquals(LocalDate.of(2026, 7, 1),
                cashFlows.get(0).getAccrualEndDate());

        assertEquals(LocalDate.of(2026, 7, 1),
                cashFlows.get(1).getAccrualStartDate());
        assertEquals(LocalDate.of(2027, 1, 1),
                cashFlows.get(1).getAccrualEndDate());
    }

    @Test
    void generatedScheduleShouldSatisfyPrincipalAndDateInvariants() {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate maturityDate = LocalDate.of(2029, 1, 1);

        CashFlowSchedule schedule = generator.generate(
                issueDate, maturityDate,
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        List<CashFlow> cashFlows = schedule.getCashFlows();

        BigDecimal totalPrincipal = BigDecimal.ZERO;
        int principalPaymentCount = 0;
        LocalDate previousDate = issueDate;

        for (CashFlow cashFlow : cashFlows) {
            assertTrue(cashFlow.getPaymentDate().isAfter(previousDate));
            assertFalse(cashFlow.getPaymentDate().isAfter(maturityDate));

            previousDate = cashFlow.getPaymentDate();
            totalPrincipal = totalPrincipal.add(
                    cashFlow.getPrincipalAmount());

            if (cashFlow.getPrincipalAmount().signum() > 0) {
                principalPaymentCount++;
            }
        }

        assertEquals(maturityDate,
                cashFlows.get(cashFlows.size() - 1).getPaymentDate());
        assertEquals(1, principalPaymentCount);
        assertEquals(0, faceValue.compareTo(totalPrincipal));
        assertEquals(0, faceValue.compareTo(
                cashFlows.get(cashFlows.size() - 1).getPrincipalAmount()));
    }

    @Test
    void couponAmountsShouldScaleLinearlyWithFaceValue() {
        CashFlowSchedule original = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("1000"), couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        CashFlowSchedule doubled = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                new BigDecimal("2000"), couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        assertEquals(original.getNumberOfPayments(),
                doubled.getNumberOfPayments());

        for (int i = 0; i < original.getNumberOfPayments(); i++) {
            BigDecimal expected = original.getCashFlows().get(i)
                    .getCouponAmount().multiply(new BigDecimal("2"));

            assertEquals(0, expected.compareTo(
                    doubled.getCashFlows().get(i).getCouponAmount()));
        }
    }

    @Test
    void couponAmountsShouldScaleLinearlyWithCouponRateWithinRoundingTolerance() {
        CashFlowSchedule original = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, new BigDecimal("0.04"),
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        CashFlowSchedule doubled = generator.generate(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                faceValue, new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        BigDecimal tolerance = new BigDecimal("0.01");

        for (int i = 0; i < original.getNumberOfPayments(); i++) {
            BigDecimal expected = original.getCashFlows().get(i)
                    .getCouponAmount().multiply(new BigDecimal("2"));

            BigDecimal actual = doubled.getCashFlows().get(i)
                    .getCouponAmount();

            assertTrue(expected.subtract(actual).abs()
                    .compareTo(tolerance) <= 0);
        }
    }

    @Test
    void shouldGenerateCorrectPaymentCountForEveryCouponFrequency() {
        LocalDate issueDate = LocalDate.of(2026, 1, 1);
        LocalDate maturityDate = LocalDate.of(2029, 1, 1);

        assertEquals(3, generator.generate(
                issueDate, maturityDate, faceValue, couponRate,
                CouponFrequency.ANNUAL, ACT_365).getNumberOfPayments());

        assertEquals(6, generator.generate(
                issueDate, maturityDate, faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365).getNumberOfPayments());

        assertEquals(12, generator.generate(
                issueDate, maturityDate, faceValue, couponRate,
                CouponFrequency.QUARTERLY, ACT_365).getNumberOfPayments());

        assertEquals(36, generator.generate(
                issueDate, maturityDate, faceValue, couponRate,
                CouponFrequency.MONTHLY, ACT_365).getNumberOfPayments());
    }

    @Test
    void shouldGenerateMaturityAnchoredDatesForEndOfMonthMaturity() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2026, 1, 31),
                LocalDate.of(2027, 1, 31),
                faceValue, couponRate,
                CouponFrequency.QUARTERLY, ACT_365
        );

        List<LocalDate> dates = schedule.getCashFlows().stream()
                .map(CashFlow::getPaymentDate)
                .toList();

        assertEquals(List.of(
                LocalDate.of(2026, 4, 30),
                LocalDate.of(2026, 7, 31),
                LocalDate.of(2026, 10, 31),
                LocalDate.of(2027, 1, 31)
        ), dates);
    }

    @Test
    void shouldGenerateMaturityAnchoredDatesForLeapDayMaturity() {
        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2023, 2, 28),
                LocalDate.of(2024, 2, 29),
                faceValue, couponRate,
                CouponFrequency.SEMIANNUAL, ACT_365
        );

        List<LocalDate> dates = schedule.getCashFlows().stream()
                .map(CashFlow::getPaymentDate)
                .toList();

        assertEquals(List.of(
                LocalDate.of(2023, 8, 29),
                LocalDate.of(2024, 2, 29)
        ), dates);
    }
}
