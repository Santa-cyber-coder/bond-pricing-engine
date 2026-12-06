package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.dto.ApiResponse;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.dto.BondPricingResponse;
import com.yubi.bondpricing.dto.BondRiskResponse;
import com.yubi.bondpricing.dto.CurveBondPricingRequest;
import com.yubi.bondpricing.dto.YieldToMaturityRequest;
import com.yubi.bondpricing.marketdata.FederalReserveYieldCurveLoader.LoadedCurve;
import com.yubi.bondpricing.service.BondPricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondController {

    private final BondPricingService bondPricingService;
    private final LoadedCurve loadedCurve;

    public BondController(
            BondPricingService bondPricingService,
            LoadedCurve loadedCurve) {

        this.bondPricingService = bondPricingService;
        this.loadedCurve = loadedCurve;
    }

    @GetMapping("/status")
    public ApiResponse getStatus() {
        return new ApiResponse(
                "Yubi Bond Pricing Engine",
                "UP",
                "Bond Pricing Engine is running successfully"
        );
    }

    @PostMapping("/price")
    public BondPricingResponse calculatePrice(
            @Valid @RequestBody BondPricingRequest request) {

        return bondPricingService.calculatePrice(request);
    }

    @PostMapping("/price/curve")
    public BondPricingResponse calculateCurvePrice(
            @Valid @RequestBody CurveBondPricingRequest request) {

        return bondPricingService.calculateCurvePrice(
                request,
                loadedCurve.curve()
        );
    }

    @PostMapping("/risk")
    public BondRiskResponse calculateRisk(
            @Valid @RequestBody BondPricingRequest request) {

        return bondPricingService.calculateRisk(request);
    }

    @PostMapping("/yield-to-maturity")
    public BigDecimal calculateYieldToMaturity(
            @Valid @RequestBody YieldToMaturityRequest request) {

        return bondPricingService.calculateYieldToMaturity(request);
    }
}