package com.yubi.bondpricing.config;

import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.demand.PriceElasticityModel;
import com.yubi.bondpricing.marketdata.FederalReserveYieldCurveLoader;
import com.yubi.bondpricing.marketdata.FederalReserveYieldCurveLoader.LoadedCurve;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPriceCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import com.yubi.bondpricing.pricing.YieldToMaturitySolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class PricingConfiguration {

    private static final String FEDERAL_RESERVE_DATASET =
            "marketdata/fed-nominal-yield-curve.csv";

    @Bean
    public CashFlowScheduleGenerator cashFlowScheduleGenerator() {
        return new CashFlowScheduleGenerator();
    }

    @Bean
    public BondPriceCalculator bondPriceCalculator() {
        return new BondPriceCalculator();
    }

    @Bean
    public AccruedInterestCalculator accruedInterestCalculator() {
        return new AccruedInterestCalculator();
    }

    @Bean
    public BondRiskCalculator bondRiskCalculator(
            BondPriceCalculator bondPriceCalculator) {
        return new BondRiskCalculator(bondPriceCalculator);
    }

    @Bean
    public YieldToMaturitySolver yieldToMaturitySolver(
            BondPriceCalculator bondPriceCalculator) {
        return new YieldToMaturitySolver(bondPriceCalculator);
    }

    @Bean
    public PriceElasticityModel priceElasticityModel() {
        return new PriceElasticityModel();
    }

    @Bean
    public FederalReserveYieldCurveLoader federalReserveYieldCurveLoader() {
        return new FederalReserveYieldCurveLoader();
    }

    @Bean
    public LoadedCurve federalReserveYieldCurve(
            FederalReserveYieldCurveLoader loader) throws IOException {

        ClassPathResource resource =
                new ClassPathResource(FEDERAL_RESERVE_DATASET);

        try (InputStream inputStream = resource.getInputStream()) {
            return loader.loadLatest(inputStream);
        }
    }
}