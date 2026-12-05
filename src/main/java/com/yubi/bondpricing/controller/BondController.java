
package com.yubi.bondpricing.controller;

import com.yubi.bondpricing.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondController {

    @GetMapping("/status")
    public ApiResponse getStatus() {
        return new ApiResponse(
                "Yubi Bond Pricing Engine",
                "UP",
                "Bond Pricing Engine is running successfully"
        );
    }
}
