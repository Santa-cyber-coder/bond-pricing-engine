package com.yubi.bondpricing.service;

import com.yubi.bondpricing.demand.PriceElasticityModel;
import com.yubi.bondpricing.dto.DemandForecastRequest;
import com.yubi.bondpricing.dto.DemandForecastResponse;
import org.springframework.stereotype.Service;

@Service
public class DemandForecastService {

    private final PriceElasticityModel priceElasticityModel;

    public DemandForecastService(
            PriceElasticityModel priceElasticityModel) {
        this.priceElasticityModel = priceElasticityModel;
    }

    public DemandForecastResponse forecast(
            DemandForecastRequest request) {

        var forecastDemand =
                priceElasticityModel.forecastDemand(
                        request.baselineDemand(),
                        request.baselinePrice(),
                        request.newPrice(),
                        request.elasticity()
                );

        return new DemandForecastResponse(forecastDemand);
    }
}