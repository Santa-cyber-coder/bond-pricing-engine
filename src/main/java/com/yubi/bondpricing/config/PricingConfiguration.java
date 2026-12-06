
package com.yubi.bondpricing.config;

import com.yubi.bondpricing.cashflow.CashFlowScheduleGenerator;
import com.yubi.bondpricing.demand.PriceElasticityModel;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPriceCalculator;
import com.yubi.bondpricing.pricing.BondRiskCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PricingConfiguration {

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
    public BondRiskCalculator bondRiskCalculator() {
        return new BondRiskCalculator();
    }

    @Bean
    public PriceElasticityModel priceElasticityModel() {
        return new PriceElasticityModel();
    }
}
