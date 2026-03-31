package com.ecommerce.orderprocessing.controller;

import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.dto.UpdateOrderStatusRequest;
import com.ecommerce.orderprocessing.exception.OrderNotFoundException;
import com.ecommerce.orderprocessing.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void updateOrderStatus_withValidData_shouldReturn200() throws Exception {
        OrderResponse response = new OrderResponse();
        response.setId(1L);
        response.setCustomerName("John Doe");
        response.setCustomerEmail("john@example.com");
        response.setStatus("PROCESSING");
        response.setItems(new ArrayList<>());
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());

        when(orderService.updateOrderStatus(eq(1L), any(UpdateOrderStatusRequest.class)))
                .thenReturn(response);

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PROCESSING");

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PROCESSING"));

        verify(orderService, times(1)).updateOrderStatus(eq(1L), any(UpdateOrderStatusRequest.class));
    }

    @Test
    void updateOrderStatus_withInvalidStatus_shouldReturn400() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), any(UpdateOrderStatusRequest.class)))
                .thenThrow(new IllegalArgumentException("Invalid order status"));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("INVALID");

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateOrderStatus_withNonExistentOrder_shouldReturn404() throws Exception {
        when(orderService.updateOrderStatus(eq(999L), any(UpdateOrderStatusRequest.class)))
                .thenThrow(new OrderNotFoundException(999L));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PROCESSING");

        mockMvc.perform(put("/api/orders/999/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
