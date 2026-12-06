package com.workspacepilot.orders.controller;

import com.workspacepilot.orders.config.CorsConfig;
import com.workspacepilot.orders.repository.InMemoryOrderRepository;
import com.workspacepilot.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import({OrderService.class, InMemoryOrderRepository.class, CorsConfig.class, GlobalExceptionHandler.class})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createThenListOrders() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName": "Alice", "totalAmount": 42.5}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.customerName").value("Alice"))
                .andExpect(jsonPath("$.totalAmount").value(42.5))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Alice"));
    }

    @Test
    void createWithInvalidBodyReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName": "", "totalAmount": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    void corsAllowsAngularDevOrigin() throws Exception {
        mockMvc.perform(get("/api/v1/orders").header("Origin", "http://localhost:4200"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void listOrdersWithoutStatusReturnsAllOrders() throws Exception {
        createOrder("Alice", "PENDING");
        createOrder("Bob", "CONFIRMED");

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].customerName", containsInAnyOrder("Alice", "Bob")));
    }

    @Test
    void listOrdersWithBlankStatusReturnsAllOrders() throws Exception {
        createOrder("Alice", "PENDING");
        createOrder("Bob", "CONFIRMED");

        mockMvc.perform(get("/api/v1/orders").param("status", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].customerName", containsInAnyOrder("Alice", "Bob")));
    }

    @Test
    void listOrdersWithWhitespaceStatusReturnsAllOrders() throws Exception {
        createOrder("Alice", "PENDING");

        mockMvc.perform(get("/api/v1/orders").param("status", "   "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerName").value("Alice"));
    }

    @Test
    void listOrdersWithValidStatusFilters() throws Exception {
        createOrder("Alice", "PENDING");
        createOrder("Bob", "CONFIRMED");

        mockMvc.perform(get("/api/v1/orders").param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerName").value("Bob"))
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }

    @Test
    void listOrdersWithValidStatusNoMatchesReturnsEmptyArray() throws Exception {
        createOrder("Alice", "PENDING");

        mockMvc.perform(get("/api/v1/orders").param("status", "CANCELLED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void listOrdersWithInvalidStatusReturnsProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/orders").param("status", "pending"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(containsString("pending")));
    }

    private void createOrder(String customerName, String status) throws Exception {
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerName": "%s", "totalAmount": 10.0, "status": "%s"}
                                """.formatted(customerName, status)))
                .andExpect(status().isCreated());
    }
}
