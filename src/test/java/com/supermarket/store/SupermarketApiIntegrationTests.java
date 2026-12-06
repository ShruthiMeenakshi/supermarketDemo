package com.supermarket.store;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SupermarketApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void startupSeedsInitialCatalogAndInventory() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.sku == 'APL-001')]").isNotEmpty());
    }

    @Test
    void guestCanCheckoutAndPayInvoice() throws Exception {
        MvcResult categoryResult = mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Integration groceries","description":"Test category"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long categoryId = readLong(categoryResult, "id");

        MvcResult productResult = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku":"TEST-001","name":"Test apples","description":"Fresh apples",
                                 "price":2.50,"categoryId":%d,"active":true}
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andReturn();
        long productId = readLong(productResult, "id");

        mockMvc.perform(put("/api/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":%d,"quantity":5,"reorderLevel":1}
                                """.formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));

        MvcResult cartResult = mockMvc.perform(post("/api/carts"))
                .andExpect(status().isCreated())
                .andReturn();
        String cartToken = readText(cartResult, "cartToken");
        long cartId = readLong(cartResult, "id");

        mockMvc.perform(get("/api/carts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)]".formatted(cartId)).isNotEmpty());

        mockMvc.perform(get("/api/carts/id/{id}", cartId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cartId))
                .andExpect(jsonPath("$.cartToken").value(cartToken));

        mockMvc.perform(post("/api/carts/{token}/items", cartToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"productId":%d,"quantity":2}
                                """.formatted(productId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5.0));

        MvcResult orderResult = mockMvc.perform(post("/api/carts/{token}/checkout", cartToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.totalAmount").value(5.0))
                .andReturn();
        long orderId = readLong(orderResult, "id");

        mockMvc.perform(get("/api/stock/product/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3));

        MvcResult invoiceResult = mockMvc.perform(get("/api/invoices/order/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("UNPAID"))
                .andReturn();
        long invoiceId = readLong(invoiceResult, "id");

        mockMvc.perform(patch("/api/invoices/{id}/payment", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paymentStatus":"PENDING","paymentReference":"demo-reference"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"));

        MvcResult paidResult = mockMvc.perform(patch("/api/invoices/{id}/payment", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paymentStatus":"PAID","paymentReference":"demo-reference"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PAID"))
                .andExpect(jsonPath("$.paidAt").isNotEmpty())
                .andReturn();
        assertEquals("demo-reference", readText(paidResult, "paymentReference"));

        mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"CANCELLED"}
                                """))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/invoices/{id}/payment", invoiceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"paymentStatus":"REFUNDED","paymentReference":"demo-reference"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("REFUNDED"));

        mockMvc.perform(patch("/api/orders/{id}/status", orderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"CANCELLED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/api/stock/product/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));
    }

    private long readLong(MvcResult result, String field) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get(field).asLong();
    }

    private String readText(MvcResult result, String field) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString()).get(field);
        return node.asText();
    }
}
