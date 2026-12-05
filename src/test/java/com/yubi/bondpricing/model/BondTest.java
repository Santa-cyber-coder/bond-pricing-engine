package com.yubi.bondpricing.model;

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
            2,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2031, 1, 1)
        );
        assertDoesNotThrow(() -> bond.validate());
    }
    @Test
    void shouldRejectNegativeFaceValue() {
        Bond bond = new Bond(
            "BOND002",
            new BigDecimal("-1000"),
            new BigDecimal("0.08"),
            2,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2031, 1, 1)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> bond.validate()
        );
    }
    @Test
    void shouldRejectNegativeCouponRate() {
        Bond bond = new Bond(
            "BOND003",
            new BigDecimal("1000"),
            new BigDecimal("-0.08"),
            2,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2031, 1, 1)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> bond.validate()
        );
    }

}