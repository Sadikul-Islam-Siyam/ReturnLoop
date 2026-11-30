package com.returnloop.catalog;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.returnloop.catalog.dto.ContainerTypeRequest;
import com.returnloop.catalog.entity.ContainerMaterial;
import com.returnloop.support.IntegrationTestBase;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class ContainerTypeControllerIT extends IntegrationTestBase {

    @Test
    void createType_asBuyer_returns403() throws Exception {
        String buyerJwt = registerAndLogin("BUYER");
        ContainerTypeRequest body = new ContainerTypeRequest(
                "Eco Lunchbox 500ml",
                ContainerMaterial.PLASTIC,
                new BigDecimal("50.00"),
                new BigDecimal("10.00"),
                7
        );

        mockMvc.perform(post("/api/v1/container-types")
                        .header(HttpHeaders.AUTHORIZATION, bearer(buyerJwt))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
