
package com.yubi.bondpricing.cashflow;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowTest {

    private final LocalDate paymentDate = LocalDate.of(2027, 1, 1);
    private final LocalDate accrualStart = LocalDate.of(2026, 7, 1);
    private final LocalDate accrualEnd = LocalDate.of(2027, 1, 1);

    @Test
    void shouldCreateValidCashFlowWithAccrualPeriod() {
        CashFlow cashFlow = new CashFlow(
                paymentDate,
                accrualStart,
                accrualEnd,
                new BigDecimal("40.00"),
                new BigDecimal("1000.00")
        );

        assertEquals(paymentDate, cashFlow.getPaymentDate());
        assertEquals(accrualStart, cashFlow.getAccrualStartDate());
        assertEquals(accrualEnd, cashFlow.getAccrualEndDate());
        assertTrue(cashFlow.hasAccrualPeriod());
        assertEquals(new BigDecimal("40.00"), cashFlow.getCouponAmount());
        assertEquals(new BigDecimal("1000.00"), cashFlow.getPrincipalAmount());
        assertEquals(new BigDecimal("1040.00"), cashFlow.getTotalAmount());
    }

    @Test
    void shouldCreateCashFlowWithoutAccrualPeriod() {
        CashFlow cashFlow = new CashFlow(
                paymentDate,
                new BigDecimal("40.00"),
                new BigDecimal("1000.00")
        );

        assertFalse(cashFlow.hasAccrualPeriod());
        assertNull(cashFlow.getAccrualStartDate());
        assertNull(cashFlow.getAccrualEndDate());
        assertEquals(new BigDecimal("1040.00"), cashFlow.getTotalAmount());
    }

    @Test
    void shouldRejectNullPaymentDate() {
        assertThrows(
                NullPointerException.class,
                () -> new CashFlow(
                        null,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNullCouponAmount() {
        assertThrows(
                NullPointerException.class,
                () -> new CashFlow(
                        paymentDate,
                        null,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNullPrincipalAmount() {
        assertThrows(
                NullPointerException.class,
                () -> new CashFlow(
                        paymentDate,
                        BigDecimal.ZERO,
                        null
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        paymentDate,
                        new BigDecimal("-1.00"),
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNegativePrincipalAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        paymentDate,
                        BigDecimal.ZERO,
                        new BigDecimal("-1.00")
                )
        );
    }

    @Test
    void shouldRejectMissingAccrualStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        paymentDate,
                        null,
                        accrualEnd,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectMissingAccrualEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        paymentDate,
                        accrualStart,
                        null,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectAccrualEndDateBeforeStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        paymentDate,
                        accrualEnd,
                        accrualStart,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectPaymentDateBeforeAccrualEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlow(
                        LocalDate.of(2026, 12, 31),
                        accrualStart,
                        accrualEnd,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldAllowPaymentDateEqualToAccrualEndDate() {
        CashFlow cashFlow = new CashFlow(
                accrualEnd,
                accrualStart,
                accrualEnd,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );

        assertTrue(cashFlow.hasAccrualPeriod());
    }

    @Test
    void shouldAllowZeroCouponAndZeroPrincipal() {
        CashFlow cashFlow = new CashFlow(
                paymentDate,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );

        assertEquals(BigDecimal.ZERO, cashFlow.getTotalAmount());
    }

    @Test
    void shouldCalculateTotalAmountCorrectly() {
        CashFlow cashFlow = new CashFlow(
                paymentDate,
                new BigDecimal("25.50"),
                new BigDecimal("1000.00")
        );

        assertEquals(
                0,
                new BigDecimal("1025.50").compareTo(cashFlow.getTotalAmount())
        );
    }
}
