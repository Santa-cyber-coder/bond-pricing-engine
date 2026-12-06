
package com.yubi.bondpricing.service;

import com.yubi.bondpricing.cashflow.CashFlowSchedule;
import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.dto.BondPricingResponse;
import com.yubi.bondpricing.dto.BondRiskResponse;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPriceCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
public class BondPricingService {

    private final CashFlowScheduleGenerator scheduleGenerator;
    private final BondPriceCalculator priceCalculator;
    private final AccruedInterestCalculator accruedInterestCalculator;
    private final BondRiskCalculator riskCalculator;

    public BondPricingService(
            CashFlowScheduleGenerator scheduleGenerator,
            BondPriceCalculator priceCalculator,
            AccruedInterestCalculator accruedInterestCalculator,
            BondRiskCalculator riskCalculator) {

        this.scheduleGenerator = Objects.requireNonNull(scheduleGenerator);
        this.priceCalculator = Objects.requireNonNull(priceCalculator);
        this.accruedInterestCalculator =
                Objects.requireNonNull(accruedInterestCalculator);
        this.riskCalculator = Objects.requireNonNull(riskCalculator);
    }

    public BondPricingResponse calculatePrice(BondPricingRequest request) {

        Objects.requireNonNull(request, "Pricing request is required");

        validateDates(request);

        CashFlowSchedule schedule = generateSchedule(request);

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
                .setScale(8, RoundingMode.HALF_EVEN);

        return new BondPricingResponse(
                dirtyPrice,
                accruedInterest,
                cleanPrice,
                schedule.getNumberOfPayments()
        );
    }

    public BondRiskResponse calculateRisk(BondPricingRequest request) {

        Objects.requireNonNull(request, "Pricing request is required");

        validateDates(request);

        CashFlowSchedule schedule = generateSchedule(request);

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

    private CashFlowSchedule generateSchedule(BondPricingRequest request) {

        return scheduleGenerator.generate(
                request.issueDate(),
                request.maturityDate(),
                request.faceValue(),
                request.couponRate(),
                request.frequency(),
                request.convention()
        );
    }

    private void validateDates(BondPricingRequest request) {

        if (!request.maturityDate().isAfter(request.issueDate())) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date"
            );
        }

        if (request.valuationDate().isBefore(request.issueDate())) {
            throw new IllegalArgumentException(
                    "Valuation date cannot be before issue date"
            );
        }

        if (!request.valuationDate().isBefore(request.maturityDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be before maturity date"
            );
        }
    }
}
