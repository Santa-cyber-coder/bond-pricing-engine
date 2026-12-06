package com.yubi.bondpricing.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BondPersistenceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateBondThroughApi() throws Exception {

        String request = """
                {
                    "bondId": "API001",
                    "faceValue": 1000,
                    "couponRate": 0.08,
                    "frequency": "SEMIANNUAL",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bondId").value("API001"))
                .andExpect(jsonPath("$.faceValue").value(1000));
    }

    @Test
    void shouldRetrieveBondThroughApi() throws Exception {

        String request = """
                {
                    "bondId": "API002",
                    "faceValue": 1000,
                    "couponRate": 0.06,
                    "frequency": "ANNUAL",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request));

        mockMvc.perform(get("/api/v1/bonds/API002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bondId").value("API002"))
                .andExpect(jsonPath("$.frequency").value("ANNUAL"));
    }

    @Test
    void shouldReturn404ForUnknownBond() throws Exception {

        mockMvc.perform(get("/api/v1/bonds/DOES_NOT_EXIST"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn409ForDuplicateBondId() throws Exception {

        String request = """
                {
                    "bondId": "API003",
                    "faceValue": 1000,
                    "couponRate": 0.08,
                    "frequency": "SEMIANNUAL",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn400WhenFaceValueIsMissing() throws Exception {

        String request = """
                {
                    "bondId": "API004",
                    "couponRate": 0.08,
                    "frequency": "SEMIANNUAL",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.faceValue").exists());
    }

    @Test
    void shouldReturn400WhenFaceValueIsNegative() throws Exception {

        String request = """
                {
                    "bondId": "API005",
                    "faceValue": -1000,
                    "couponRate": 0.08,
                    "frequency": "SEMIANNUAL",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.faceValue").exists());
    }

    @Test
    void shouldReturn400ForInvalidCouponFrequency() throws Exception {

        String request = """
                {
                    "bondId": "API006",
                    "faceValue": 1000,
                    "couponRate": 0.08,
                    "frequency": "WEEKLY",
                    "issueDate": "2026-01-01",
                    "maturityDate": "2031-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/bonds")
                .contentType(APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());
    }
}