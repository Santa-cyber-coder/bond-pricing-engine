package com.yubi.bondpricing.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DemandControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldForecastDemandForValidRequest() throws Exception {

        String request = """
                {
                    "baselineDemand": 1000,
                    "baselinePrice": 1000,
                    "newPrice": 1100,
                    "elasticity": 1.5
                }
                """;

        mockMvc.perform(post("/api/v1/demand/forecast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.forecastDemand").isNumber())
                .andExpect(jsonPath("$.forecastDemand")
                        .value(greaterThan(0.0)))
                .andExpect(jsonPath("$.forecastDemand")
                        .value(lessThan(1000.0)));
    }

    @Test
    void shouldRejectZeroBaselinePrice() throws Exception {

        String request = """
                {
                    "baselineDemand": 1000,
                    "baselinePrice": 0,
                    "newPrice": 1100,
                    "elasticity": 1.5
                }
                """;

        mockMvc.perform(post("/api/v1/demand/forecast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}