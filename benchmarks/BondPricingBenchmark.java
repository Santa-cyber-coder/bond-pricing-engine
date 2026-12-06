
import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.pricing.BondPriceCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BondPricingBenchmark {

    private static final int WARMUP_ITERATIONS = 5_000;
    private static final int MEASURED_ITERATIONS = 20_000;

    public static void main(String[] args) {

        CashFlowScheduleGenerator generator =
                new CashFlowScheduleGenerator();

        BondPriceCalculator calculator =
                new BondPriceCalculator();

        CashFlowSchedule schedule = generator.generate(
                LocalDate.of(2020, 1, 1),
                LocalDate.of(2030, 1, 1),
                new BigDecimal("1000.00"),
                new BigDecimal("0.05"),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACT_ACT
        );

        LocalDate valuationDate = LocalDate.of(2025, 1, 1);
        BigDecimal annualYield = new BigDecimal("0.045");

        // Warm-up: allow the JVM to optimize frequently used code.
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            calculator.calculateDirtyPrice(
                    schedule,
                    valuationDate,
                    annualYield,
                    CouponFrequency.SEMIANNUAL,
                    DayCountConvention.ACT_ACT
            );
        }

        BigDecimal checksum = BigDecimal.ZERO;

        long start = System.nanoTime();

        for (int i = 0; i < MEASURED_ITERATIONS; i++) {
            checksum = checksum.add(
                    calculator.calculateDirtyPrice(
                            schedule,
                            valuationDate,
                            annualYield,
                            CouponFrequency.SEMIANNUAL,
                            DayCountConvention.ACT_ACT
                    )
            );
        }

        long elapsedNanos = System.nanoTime() - start;

        double averageMicros =
                (double) elapsedNanos / MEASURED_ITERATIONS / 1_000.0;

        double throughput =
                (double) MEASURED_ITERATIONS * 1_000_000_000.0
                        / elapsedNanos;

        System.out.println("===== BOND PRICING BENCHMARK =====");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Warm-up iterations: " + WARMUP_ITERATIONS);
        System.out.println("Measured iterations: " + MEASURED_ITERATIONS);
        System.out.println("Cash-flow count: " + schedule.getNumberOfPayments());
        System.out.println("Elapsed milliseconds: " + elapsedNanos / 1_000_000.0);
        System.out.println("Average latency (microseconds): " + averageMicros);
        System.out.println("Throughput (calculations/second): " + throughput);
        System.out.println("Checksum: " + checksum);
    }
}
