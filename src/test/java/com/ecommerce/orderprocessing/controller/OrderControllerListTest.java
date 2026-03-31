package com.ecommerce.orderprocessing.controller;

import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerListTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void getAllOrders_shouldReturn200WithAllOrders() throws Exception {
        OrderResponse order1 = createOrderResponse(1L, "John Doe", "PENDING");
        OrderResponse order2 = createOrderResponse(2L, "Jane Doe", "PROCESSING");

        when(orderService.getAllOrders(null)).thenReturn(Arrays.asList(order1, order2));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(orderService, times(1)).getAllOrders(null);
    }

    @Test
    void getAllOrders_withStatusFilter_shouldReturnFilteredResults() throws Exception {
        OrderResponse order = createOrderResponse(1L, "John Doe", "PENDING");

        when(orderService.getAllOrders(OrderStatus.PENDING)).thenReturn(Collections.singletonList(order));

        mockMvc.perform(get("/api/orders")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(orderService, times(1)).getAllOrders(OrderStatus.PENDING);
    }

    @Test
    void getAllOrders_whenNoOrders_shouldReturnEmptyList() throws Exception {
        when(orderService.getAllOrders(null)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private OrderResponse createOrderResponse(Long id, String customerName, String status) {
        OrderResponse response = new OrderResponse();
        response.setId(id);
        response.setCustomerName(customerName);
        response.setCustomerEmail(customerName.toLowerCase().replace(" ", ".") + "@example.com");
        response.setStatus(status);
        response.setItems(new ArrayList<>());
        response.setTotalAmount(0.0);
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());
        return response;
    }
}
