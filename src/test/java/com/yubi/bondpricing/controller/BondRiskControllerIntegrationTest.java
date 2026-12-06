
package com.yubi.bondpricing.controller;

import tools.jackson.databind.ObjectMapper;
import com.yubi.bondpricing.dto.BondPricingRequest;
import com.yubi.bondpricing.cashflow.CouponFrequency;
import com.yubi.bondpricing.convention.DayCountConvention;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BondRiskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void validRiskRequestShouldReturnDurationAndConvexity()
            throws Exception {

        BondPricingRequest request = new BondPricingRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2026, 1, 1),
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                new BigDecimal("0.05"),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365_FIXED
        );

        mockMvc.perform(post("/api/v1/bonds/risk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.macaulayDuration").isNumber())
                .andExpect(jsonPath("$.modifiedDuration").isNumber())
                .andExpect(jsonPath("$.convexity").isNumber());
    }

    @Test
    void invalidRiskRequestShouldReturnBadRequest()
            throws Exception {

        String invalidRequest = """
                {
                    "issueDate": "2025-01-01",
                    "maturityDate": "2027-01-01",
                    "valuationDate": "2026-01-01",
                    "faceValue": 1000,
                    "couponRate": 0.08,
                    "annualYield": 0.05,
                    "frequency": "ANNUAL",
                    "convention": "INVALID_CONVENTION"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds/risk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
}
