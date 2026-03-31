package com.ecommerce.orderprocessing.controller;

import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.exception.InvalidOrderStateException;
import com.ecommerce.orderprocessing.exception.OrderNotFoundException;
import com.ecommerce.orderprocessing.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerCancelTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void cancelOrder_withPendingOrder_shouldReturn200() throws Exception {
        OrderResponse response = new OrderResponse();
        response.setId(1L);
        response.setCustomerName("John Doe");
        response.setCustomerEmail("john@example.com");
        response.setStatus("CANCELLED");
        response.setItems(new ArrayList<>());
        response.setCreatedAt(LocalDateTime.now());
        response.setUpdatedAt(LocalDateTime.now());

        when(orderService.cancelOrder(1L)).thenReturn(response);

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(orderService, times(1)).cancelOrder(1L);
    }

    @Test
    void cancelOrder_withNonPendingOrder_shouldReturn400() throws Exception {
        when(orderService.cancelOrder(1L))
                .thenThrow(new InvalidOrderStateException("Cannot cancel order with status: PROCESSING"));

        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isBadRequest());

        verify(orderService, times(1)).cancelOrder(1L);
    }

    @Test
    void cancelOrder_withNonExistentOrder_shouldReturn404() throws Exception {
        when(orderService.cancelOrder(999L)).thenThrow(new OrderNotFoundException(999L));

        mockMvc.perform(delete("/api/orders/999"))
                .andExpect(status().isNotFound());

        verify(orderService, times(1)).cancelOrder(999L);
    }
}
