package com.ecommerce.orderprocessing.controller;

import com.ecommerce.orderprocessing.dto.CreateOrderItemRequest;
import com.ecommerce.orderprocessing.dto.CreateOrderRequest;
import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerCreateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private CreateOrderRequest validRequest;
    private OrderResponse mockResponse;

    @BeforeEach
    void setUp() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(1);
        item.setUnitPrice(999.99);

        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);

        validRequest = new CreateOrderRequest();
        validRequest.setCustomerName("John Doe");
        validRequest.setCustomerEmail("john@example.com");
        validRequest.setItems(items);

        mockResponse = new OrderResponse();
        mockResponse.setId(1L);
        mockResponse.setCustomerName("John Doe");
        mockResponse.setCustomerEmail("john@example.com");
        mockResponse.setStatus("PENDING");
        mockResponse.setCreatedAt(LocalDateTime.now());
        mockResponse.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void createOrder_withValidData_shouldReturn201Created() throws Exception {
        when(orderService.createOrder(any(CreateOrderRequest.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("John Doe"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(orderService, times(1)).createOrder(any(CreateOrderRequest.class));
    }

    @Test
    void createOrder_withInvalidData_shouldReturn400BadRequest() throws Exception {
        validRequest.setCustomerName(null);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(CreateOrderRequest.class));
    }

    @Test
    void createOrder_withEmptyItems_shouldReturn400BadRequest() throws Exception {
        validRequest.setItems(new ArrayList<>());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isBadRequest());

        verify(orderService, never()).createOrder(any(CreateOrderRequest.class));
    }
}
