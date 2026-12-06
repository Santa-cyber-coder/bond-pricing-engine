
package com.yubi.bondpricing.service;

import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.dto.BondPricingResponse;
import com.yubi.bondpricing.dto.BondRiskResponse;
import com.yubi.bondpricing.dto.YieldToMaturityRequest;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPriceCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.YieldToMaturitySolver;
import org.springframework.stereotype.Service;
import com.yubi.bondpricing.dto.CurveBondPricingRequest;
import com.yubi.bondpricing.marketdata.ZeroRateCurve;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

@Service
public class BondPricingService {

    private static final int PRICE_SCALE = 8;

    private final CashFlowScheduleGenerator scheduleGenerator;
    private final BondPriceCalculator priceCalculator;
    private final AccruedInterestCalculator accruedInterestCalculator;
    private final BondRiskCalculator riskCalculator;
    private final YieldToMaturitySolver yieldSolver;

    public BondPricingService(
            CashFlowScheduleGenerator scheduleGenerator,
            BondPriceCalculator priceCalculator,
            AccruedInterestCalculator accruedInterestCalculator,
            BondRiskCalculator riskCalculator,
            YieldToMaturitySolver yieldSolver) {

        this.scheduleGenerator = Objects.requireNonNull(scheduleGenerator);
        this.priceCalculator = Objects.requireNonNull(priceCalculator);
        this.accruedInterestCalculator =
                Objects.requireNonNull(accruedInterestCalculator);
        this.riskCalculator = Objects.requireNonNull(riskCalculator);
        this.yieldSolver = Objects.requireNonNull(yieldSolver);
    }
    public BondPricingResponse calculatePrice(BondPricingRequest request) {
        Objects.requireNonNull(request, "Pricing request is required");
        CashFlowSchedule schedule = createSchedule(
                request.issueDate(),
                request.maturityDate(),
                request.valuationDate(),
                request.faceValue(),
                request.couponRate(),
                request.frequency(),
                request.convention()
        );
        BigDecimal dirtyPrice = priceCalculator.calculateDirtyPrice(
                schedule,
                request.valuationDate(),
                request.annualYield(),
                request.frequency(),
                request.convention()
        );

        BigDecimal accruedInterest = accruedInterestCalculator.calculate(
                schedule,
                request.valuationDate(),
                request.convention()
        );

        BigDecimal cleanPrice = dirtyPrice.subtract(accruedInterest)
                .setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);
                return new BondPricingResponse(
                        dirtyPrice,
                        accruedInterest,
                        cleanPrice,
                        schedule.getNumberOfPayments()
                );
        }
    public BondPricingResponse calculateCurvePrice(
        CurveBondPricingRequest request,
        ZeroRateCurve zeroRateCurve) {

                Objects.requireNonNull(request, "Pricing request is required");
                Objects.requireNonNull(zeroRateCurve, "Zero-rate curve is required");
                CashFlowSchedule schedule = createSchedule(
                        request.issueDate(),
                        request.maturityDate(),
                        request.valuationDate(),
                        request.faceValue(),
                        request.couponRate(),
                        request.frequency(),
                        request.convention()
                );
                BigDecimal dirtyPrice = priceCalculator.calculateDirtyPrice(
                        schedule,
                        request.valuationDate(),
                        zeroRateCurve,
                        request.convention()
                );

                BigDecimal accruedInterest = accruedInterestCalculator.calculate(
                        schedule,
                        request.valuationDate(),
                        request.convention()
                );

                BigDecimal cleanPrice = dirtyPrice.subtract(accruedInterest)
                        .setScale(PRICE_SCALE, RoundingMode.HALF_EVEN);

                return new BondPricingResponse(
                        dirtyPrice,
                        accruedInterest,
                        cleanPrice,
                        schedule.getNumberOfPayments()
                );
    }
    public BondRiskResponse calculateRisk(BondPricingRequest request) {

        Objects.requireNonNull(request, "Pricing request is required");

        CashFlowSchedule schedule = createSchedule(
                request.issueDate(),
                request.maturityDate(),
                request.valuationDate(),
                request.faceValue(),
                request.couponRate(),
                request.frequency(),
                request.convention()
        );

        BigDecimal macaulayDuration =
                riskCalculator.calculateMacaulayDuration(
                        schedule,
                        request.valuationDate(),
                        request.annualYield(),
                        request.frequency(),
                        request.convention()
                );

        BigDecimal modifiedDuration =
                riskCalculator.calculateModifiedDuration(
                        schedule,
                        request.valuationDate(),
                        request.annualYield(),
                        request.frequency(),
                        request.convention()
                );

        BigDecimal convexity =
                riskCalculator.calculateConvexity(
                        schedule,
                        request.valuationDate(),
                        request.annualYield(),
                        request.frequency(),
                        request.convention()
                );

        return new BondRiskResponse(
                macaulayDuration,
                modifiedDuration,
                convexity
        );
    }

    public BigDecimal calculateYieldToMaturity(
            YieldToMaturityRequest request) {

        Objects.requireNonNull(request, "YTM request is required");

        CashFlowSchedule schedule = createSchedule(
                request.issueDate(),
                request.maturityDate(),
                request.valuationDate(),
                request.faceValue(),
                request.couponRate(),
                request.frequency(),
                request.convention()
        );

        return yieldSolver.solve(
                schedule,
                request.valuationDate(),
                request.marketDirtyPrice(),
                request.frequency(),
                request.convention()
        );
    }

    private CashFlowSchedule createSchedule(
            LocalDate issueDate,
            LocalDate maturityDate,
            LocalDate valuationDate,
            BigDecimal faceValue,
            BigDecimal couponRate,
            CouponFrequency frequency,
            DayCountConvention convention) {

        validateDates(issueDate, maturityDate, valuationDate);

        return scheduleGenerator.generate(
                issueDate,
                maturityDate,
                faceValue,
                couponRate,
                frequency,
                convention
        );
    }

    private void validateDates(
            LocalDate issueDate,
            LocalDate maturityDate,
            LocalDate valuationDate) {

        Objects.requireNonNull(issueDate, "Issue date is required");
        Objects.requireNonNull(maturityDate, "Maturity date is required");
        Objects.requireNonNull(valuationDate, "Valuation date is required");

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date"
            );
        }

        if (valuationDate.isBefore(issueDate)) {
            throw new IllegalArgumentException(
                    "Valuation date cannot be before issue date"
            );
        }

        if (!valuationDate.isBefore(maturityDate)) {
            throw new IllegalArgumentException(
                    "Valuation date must be before maturity date"
            );
        }
    }
}
