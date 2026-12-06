package com.yubi.bondpricing.persistence;

import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.exception.BondAlreadyExistsException;
import com.yubi.bondpricing.model.Bond;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BondPersistenceIntegrationTest {

    @Autowired
    private BondPersistenceService persistenceService;

    @Autowired
    private BondRepository bondRepository;

    @Test
    void shouldSaveAndRetrieveBond() {

        Bond bond = new Bond(
                "TEST001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                CouponFrequency.SEMIANNUAL,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2031, 1, 1)
        );

        Bond saved = persistenceService.createBond(bond);

        assertEquals("TEST001", saved.getBondId());

        Bond retrieved = persistenceService
                .findBondById("TEST001")
                .orElseThrow();

        assertEquals(bond.getFaceValue(), retrieved.getFaceValue());
        assertEquals(bond.getCouponRate(), retrieved.getCouponRate());
        assertEquals(bond.getFrequency(), retrieved.getFrequency());
        assertEquals(bond.getMaturityDate(), retrieved.getMaturityDate());
    }

    @Test
    void shouldRejectDuplicateBondId() {

        Bond bond = new Bond(
                "TEST002",
                new BigDecimal("1000"),
                new BigDecimal("0.06"),
                CouponFrequency.ANNUAL,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2031, 1, 1)
        );

        persistenceService.createBond(bond);

        assertThrows(
                BondAlreadyExistsException.class,
                () -> persistenceService.createBond(bond)
        );
    }

    @Test
    void shouldReturnEmptyForUnknownBondId() {

        assertTrue(
                persistenceService.findBondById("UNKNOWN")
                        .isEmpty()
        );
    }
}