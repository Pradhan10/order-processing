package com.ecommerce.orderprocessing.service;

import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceListTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void getAllOrders_whenOrdersExist_shouldReturnAllOrders() {
        Order order1 = createOrder(1L, "John Doe", OrderStatus.PENDING);
        Order order2 = createOrder(2L, "Jane Doe", OrderStatus.PROCESSING);

        when(orderRepository.findAll()).thenReturn(Arrays.asList(order1, order2));

        List<OrderResponse> responses = orderService.getAllOrders(null);

        assertEquals(2, responses.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void getAllOrders_filteredByPending_shouldReturnOnlyPendingOrders() {
        Order order1 = createOrder(1L, "John Doe", OrderStatus.PENDING);
        Order order2 = createOrder(2L, "Jane Doe", OrderStatus.PENDING);

        when(orderRepository.findByStatus(OrderStatus.PENDING)).thenReturn(Arrays.asList(order1, order2));

        List<OrderResponse> responses = orderService.getAllOrders(OrderStatus.PENDING);

        assertEquals(2, responses.size());
        responses.forEach(r -> assertEquals("PENDING", r.getStatus()));
        verify(orderRepository, times(1)).findByStatus(OrderStatus.PENDING);
    }

    @Test
    void getAllOrders_filteredByProcessing_shouldReturnOnlyProcessingOrders() {
        Order order = createOrder(1L, "John Doe", OrderStatus.PROCESSING);

        when(orderRepository.findByStatus(OrderStatus.PROCESSING)).thenReturn(Arrays.asList(order));

        List<OrderResponse> responses = orderService.getAllOrders(OrderStatus.PROCESSING);

        assertEquals(1, responses.size());
        assertEquals("PROCESSING", responses.get(0).getStatus());
    }

    @Test
    void getAllOrders_whenNoOrdersExist_shouldReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(new ArrayList<>());

        List<OrderResponse> responses = orderService.getAllOrders(null);

        assertTrue(responses.isEmpty());
    }

    @Test
    void getAllOrders_withNullStatusFilter_shouldReturnAllOrders() {
        Order order1 = createOrder(1L, "John Doe", OrderStatus.PENDING);
        Order order2 = createOrder(2L, "Jane Doe", OrderStatus.PROCESSING);

        when(orderRepository.findAll()).thenReturn(Arrays.asList(order1, order2));

        List<OrderResponse> responses = orderService.getAllOrders(null);

        assertEquals(2, responses.size());
        verify(orderRepository, times(1)).findAll();
        verify(orderRepository, never()).findByStatus(any());
    }

    private Order createOrder(Long id, String customerName, OrderStatus status) {
        Order order = new Order();
        order.setId(id);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerName.toLowerCase().replace(" ", ".") + "@example.com");
        order.setStatus(status);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }
}
