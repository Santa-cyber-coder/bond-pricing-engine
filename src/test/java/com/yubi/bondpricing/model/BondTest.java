package com.yubi.bondpricing.model;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondTest {

    @Test
    void shouldAcceptValidBond() {

        Bond bond = new Bond(
                "BOND001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2031, 1, 1)
        );

        assertEquals("BOND001", bond.getBondId());
        assertEquals(new BigDecimal("1000"), bond.getFaceValue());
        assertEquals(new BigDecimal("0.08"), bond.getCouponRate());
        assertEquals(CouponFrequency.SEMIANNUAL, bond.getFrequency());
    }

    @Test
    void shouldRejectNegativeFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND002",
                        new BigDecimal("-1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.SEMIANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNegativeCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND003",
                        new BigDecimal("1000"),
                        new BigDecimal("-0.08"),
                        CouponFrequency.SEMIANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectEmptyBondId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        " ",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectMaturityDateBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND005",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2031, 1, 1),
                        LocalDate.of(2026, 1, 1)
                )
        );
    }

    @Test
    void shouldAcceptZeroCouponBond() {

        assertDoesNotThrow(
                () -> new Bond(
                        "BOND006",
                        new BigDecimal("1000"),
                        BigDecimal.ZERO,
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }
}