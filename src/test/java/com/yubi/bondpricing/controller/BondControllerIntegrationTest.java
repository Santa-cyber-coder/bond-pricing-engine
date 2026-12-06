
package com.yubi.bondpricing.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BondControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Map<String, Object> validRequest() {
        Map<String, Object> request = new LinkedHashMap<>();

        request.put("issueDate", "2025-01-01");
        request.put("maturityDate", "2027-01-01");
        request.put("valuationDate", "2026-04-01");
        request.put("faceValue", 1000.00);
        request.put("couponRate", 0.08);
        request.put("annualYield", 0.07);
        request.put("frequency", "SEMIANNUAL");
        request.put("convention", "ACT_365_FIXED");

        return request;
    }

    private Map<String, Object> validYtmRequest() {
        Map<String, Object> request = new LinkedHashMap<>();

        request.put("issueDate", "2025-01-01");
        request.put("maturityDate", "2027-01-01");
        request.put("valuationDate", "2026-04-01");
        request.put("faceValue", 1000.00);
        request.put("couponRate", 0.08);
        request.put("marketDirtyPrice", 1010.00);
        request.put("frequency", "SEMIANNUAL");
        request.put("convention", "ACT_365_FIXED");

        return request;
    }

    private Map<String, Object> validCurveRequest() {
        Map<String, Object> request = new LinkedHashMap<>();

        request.put("issueDate", "2024-11-27");
        request.put("maturityDate", "2031-11-27");
        request.put("valuationDate", "2026-11-27");
        request.put("faceValue", 1000.00);
        request.put("couponRate", 0.05);
        request.put("frequency", "ANNUAL");
        request.put("convention", "ACT_ACT");

        return request;
    }

    @Test
    void shouldReturnSuccessfulBondPricingResponse() throws Exception {
        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dirtyPrice").exists())
                .andExpect(jsonPath("$.accruedInterest").exists())
                .andExpect(jsonPath("$.cleanPrice").exists())
                .andExpect(jsonPath("$.numberOfPayments").value(4));
    }

    @Test
    void shouldRejectNegativeFaceValue() throws Exception {
        Map<String, Object> request = validRequest();
        request.put("faceValue", -1000.00);

        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.faceValue")
                        .value("Face value must be positive"));
    }

    @Test
    void shouldRejectInvalidCouponFrequency() throws Exception {
        Map<String, Object> request = validRequest();
        request.put("frequency", "WEEKLY");

        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Invalid request body. Check your JSON format, dates, and enum values."
                ));
    }

    @Test
    void shouldRejectInvalidDateFormat() throws Exception {
        Map<String, Object> request = validRequest();
        request.put("issueDate", "01-01-2025");

        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldCalculateYieldToMaturity() throws Exception {
        mockMvc.perform(post("/api/v1/bonds/yield-to-maturity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validYtmRequest())))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectNegativeMarketDirtyPrice() throws Exception {
        Map<String, Object> request = validYtmRequest();
        request.put("marketDirtyPrice", -100.00);

        mockMvc.perform(post("/api/v1/bonds/yield-to-maturity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidYtmBondDates() throws Exception {
        Map<String, Object> request = validYtmRequest();
        request.put("maturityDate", "2024-01-01");

        mockMvc.perform(post("/api/v1/bonds/yield-to-maturity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldCalculateBondPriceUsingMarketCurve() throws Exception {
        mockMvc.perform(post("/api/v1/bonds/price/curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validCurveRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dirtyPrice").exists())
                .andExpect(jsonPath("$.accruedInterest").exists())
                .andExpect(jsonPath("$.cleanPrice").exists())
                .andExpect(jsonPath("$.numberOfPayments").value(7));
    }

    @Test
    void shouldRejectInvalidCurvePricingRequest() throws Exception {
        Map<String, Object> request = validCurveRequest();
        request.put("faceValue", 0);

        mockMvc.perform(post("/api/v1/bonds/price/curve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }
}
