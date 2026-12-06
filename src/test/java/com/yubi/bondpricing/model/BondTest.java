
package com.yubi.bondpricing.model;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondTest {

    private Bond createValidBond() {
        return new Bond(
                "BOND001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2031, 1, 1)
        );
    }

    @Test
    void shouldAcceptValidBond() {

        Bond bond = createValidBond();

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
    void shouldRejectZeroFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND002",
                        BigDecimal.ZERO,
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
    void shouldRejectNullBondId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        null,
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullFaceValue() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND007",
                        null,
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullCouponRate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND008",
                        new BigDecimal("1000"),
                        null,
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullFrequency() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND009",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        null,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND010",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        null,
                        LocalDate.of(2031, 1, 1)
                )
        );
    }

    @Test
    void shouldRejectNullMaturityDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND011",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        null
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
    void shouldRejectMaturityDateEqualToIssueDate() {

        LocalDate date = LocalDate.of(2026, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Bond(
                        "BOND012",
                        new BigDecimal("1000"),
                        new BigDecimal("0.08"),
                        CouponFrequency.ANNUAL,
                        date,
                        date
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

    @Test
    void shouldAcceptHighCouponRateWithoutArbitraryLimit() {

        assertDoesNotThrow(
                () -> new Bond(
                        "BOND013",
                        new BigDecimal("1000"),
                        new BigDecimal("1.50"),
                        CouponFrequency.ANNUAL,
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2031, 1, 1)
                )
        );
    }
}
