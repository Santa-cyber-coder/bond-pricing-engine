
package com.yubi.bondpricing.cashflow;

public enum CouponFrequency {

    ANNUAL(1, 12),
    SEMIANNUAL(2, 6),
    QUARTERLY(4, 3),
    MONTHLY(12, 1);

    private final int paymentsPerYear;
    private final int monthsPerPeriod;

    CouponFrequency(int paymentsPerYear, int monthsPerPeriod) {
        this.paymentsPerYear = paymentsPerYear;
        this.monthsPerPeriod = monthsPerPeriod;
    }

    public int getPaymentsPerYear() {
        return paymentsPerYear;
    }

    public int getMonthsPerPeriod() {
        return monthsPerPeriod;
    }
}
