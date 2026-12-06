
package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.dto.ApiResponse;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.dto.BondPricingResponse;
import com.yubi.bondpricing.dto.BondRiskResponse;
import com.yubi.bondpricing.service.BondPricingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondController {

    private final BondPricingService bondPricingService;

    public BondController(BondPricingService bondPricingService) {
        this.bondPricingService = bondPricingService;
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

    @PostMapping("/risk")
    public BondRiskResponse calculateRisk(
            @Valid @RequestBody BondPricingRequest request) {

        return bondPricingService.calculateRisk(request);
    }
}
