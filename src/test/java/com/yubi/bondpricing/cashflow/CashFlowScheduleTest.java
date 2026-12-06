
package com.yubi.bondpricing.cashflow;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleTest {

    private CashFlow createCashFlow(int year, String coupon) {
        return new CashFlow(
                LocalDate.of(year, 1, 1),
                new BigDecimal(coupon),
                BigDecimal.ZERO
        );
    }

    @Test
    void shouldCreateScheduleWithValidCashFlows() {
        CashFlowSchedule schedule = new CashFlowSchedule(
                List.of(
                        createCashFlow(2027, "40.00"),
                        createCashFlow(2028, "40.00"),
                        createCashFlow(2029, "1040.00")
                )
        );

        assertEquals(3, schedule.getNumberOfPayments());
    }

    @Test
    void shouldRejectNullCashFlowList() {
        assertThrows(
                NullPointerException.class,
                () -> new CashFlowSchedule(null)
        );
    }

    @Test
    void shouldRejectEmptyCashFlowList() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlowSchedule(List.of())
        );
    }

    @Test
    void shouldRejectNullCashFlowElement() {
        List<CashFlow> flows = new ArrayList<>();
        flows.add(createCashFlow(2027, "40.00"));
        flows.add(null);

        assertThrows(
                NullPointerException.class,
                () -> new CashFlowSchedule(flows)
        );
    }

    @Test
    void shouldRejectUnorderedPaymentDates() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlowSchedule(
                        List.of(
                                createCashFlow(2028, "40.00"),
                                createCashFlow(2027, "40.00")
                        )
                )
        );
    }

    @Test
    void shouldRejectDuplicatePaymentDates() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CashFlowSchedule(
                        List.of(
                                createCashFlow(2027, "40.00"),
                                createCashFlow(2027, "50.00")
                        )
                )
        );
    }

    @Test
    void shouldDefensivelyCopyInputList() {
        List<CashFlow> original = new ArrayList<>();
        original.add(createCashFlow(2027, "40.00"));

        CashFlowSchedule schedule = new CashFlowSchedule(original);

        original.add(createCashFlow(2028, "40.00"));

        assertEquals(1, schedule.getNumberOfPayments());
    }

    @Test
    void shouldPreventModificationOfReturnedCashFlowList() {
        CashFlowSchedule schedule = new CashFlowSchedule(
                List.of(createCashFlow(2027, "40.00"))
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> schedule.getCashFlows().add(
                        createCashFlow(2028, "40.00")
                )
        );
    }

    @Test
    void shouldReturnCashFlowsInChronologicalOrder() {
        CashFlowSchedule schedule = new CashFlowSchedule(
                List.of(
                        createCashFlow(2027, "40.00"),
                        createCashFlow(2028, "40.00"),
                        createCashFlow(2029, "1040.00")
                )
        );

        List<CashFlow> flows = schedule.getCashFlows();

        assertTrue(
                flows.get(0).getPaymentDate()
                        .isBefore(flows.get(1).getPaymentDate())
        );

        assertTrue(
                flows.get(1).getPaymentDate()
                        .isBefore(flows.get(2).getPaymentDate())
        );
    }
}
