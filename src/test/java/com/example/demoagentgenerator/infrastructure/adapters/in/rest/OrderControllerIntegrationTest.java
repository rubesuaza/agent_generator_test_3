package com.example.demoagentgenerator.infrastructure.adapters.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for OrderController (REST input adapter).
 * Uses full Spring context and InMemoryOrderRepository.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("OrderController")
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("POST /orders")
    class CreateOrder {
        @Test
        void createsOrderAndReturns201WithBody() throws Exception {
            UUID customerId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            String body = objectMapper.writeValueAsString(Map.of(
                    "customerId", customerId.toString(),
                    "items", List.of(Map.of(
                            "productId", productId.toString(),
                            "quantity", 2,
                            "unitPriceAmount", new BigDecimal("5.00"),
                            "unitPriceCurrency", "USD"
                    ))
            ));

            mockMvc.perform(post("/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").exists())
                    .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.totalAmount").value(10.0))
                    .andExpect(jsonPath("$.items").isArray())
                    .andExpect(jsonPath("$.items.length()").value(1));
        }
    }

    @Nested
    @DisplayName("GET /orders/{id}")
    class GetOrder {
        @Test
        void returns200AndOrderWhenExists() throws Exception {
            UUID customerId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            String createBody = objectMapper.writeValueAsString(Map.of(
                    "customerId", customerId.toString(),
                    "items", List.of(Map.of(
                            "productId", productId.toString(),
                            "quantity", 1,
                            "unitPriceAmount", new BigDecimal("15.00"),
                            "unitPriceCurrency", "USD"
                    ))
            ));

            String createResponse = mockMvc.perform(post("/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createBody))
                    .andExpect(status().isCreated())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            String orderId = objectMapper.readTree(createResponse).get("id").asText();

            mockMvc.perform(get("/orders/" + orderId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(orderId))
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andExpect(jsonPath("$.totalAmount").value(15.0));
        }

        @Test
        void returns404WhenOrderNotFound() throws Exception {
            mockMvc.perform(get("/orders/" + UUID.randomUUID()))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /orders/{id}/pay")
    class MarkAsPaid {
        @Test
        void returns200AndPaidStatusWhenTotalAtLeast10() throws Exception {
            String createBody = objectMapper.writeValueAsString(Map.of(
                    "customerId", UUID.randomUUID().toString(),
                    "items", List.of(Map.of(
                            "productId", UUID.randomUUID().toString(),
                            "quantity", 2,
                            "unitPriceAmount", new BigDecimal("5.00"),
                            "unitPriceCurrency", "USD"
                    ))
            ));
            String createResponse = mockMvc.perform(post("/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createBody))
                    .andExpect(status().isCreated())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            String orderId = objectMapper.readTree(createResponse).get("id").asText();

            mockMvc.perform(post("/orders/" + orderId + "/pay"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("PAID"));
        }
    }
}
