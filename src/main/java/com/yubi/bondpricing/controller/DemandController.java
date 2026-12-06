package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.dto.DemandForecastRequest;
import com.yubi.bondpricing.dto.DemandForecastResponse;
import com.yubi.bondpricing.service.DemandForecastService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/demand")
public class DemandController {

    private final DemandForecastService demandForecastService;

    public DemandController(
            DemandForecastService demandForecastService) {
        this.demandForecastService = demandForecastService;
    }

    @PostMapping("/forecast")
    public DemandForecastResponse forecastDemand(
            @Valid @RequestBody DemandForecastRequest request) {

        return demandForecastService.forecast(request);
    }
}