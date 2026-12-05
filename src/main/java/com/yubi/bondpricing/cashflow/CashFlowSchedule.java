
package com.yubi.bondpricing.cashflow;

import java.util.List;
import java.util.Objects;

public final class CashFlowSchedule {

    private final List<CashFlow> cashFlows;

    public CashFlowSchedule(List<CashFlow> cashFlows) {

        Objects.requireNonNull(
                cashFlows,
                "Cash-flow list is required"
        );

        if (cashFlows.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cash-flow schedule cannot be empty"
            );
        }

        List<CashFlow> copiedFlows = List.copyOf(cashFlows);

        for (int i = 1; i < copiedFlows.size(); i++) {

            if (!copiedFlows.get(i).getPaymentDate()
                    .isAfter(copiedFlows.get(i - 1).getPaymentDate())) {

                throw new IllegalArgumentException(
                        "Cash flows must have strictly increasing payment dates"
                );
            }
        }

        this.cashFlows = copiedFlows;
    }

    public List<CashFlow> getCashFlows() {
        return cashFlows;
    }

    public int getNumberOfPayments() {
        return cashFlows.size();
    }
}
