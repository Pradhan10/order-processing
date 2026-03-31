package com.ecommerce.orderprocessing.service;

import com.ecommerce.orderprocessing.dto.UpdateOrderStatusRequest;
import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.exception.OrderNotFoundException;
import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceUpdateStatusTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void updateOrderStatus_fromPendingToProcessing_shouldSucceed() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = new Order();
        updatedOrder.setId(1L);
        updatedOrder.setCustomerName("John Doe");
        updatedOrder.setCustomerEmail("john@example.com");
        updatedOrder.setStatus(OrderStatus.PROCESSING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PROCESSING");

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertEquals("PROCESSING", response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_fromProcessingToShipped_shouldSucceed() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PROCESSING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("SHIPPED");

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertEquals("SHIPPED", response.getStatus());
    }

    @Test
    void updateOrderStatus_fromShippedToDelivered_shouldSucceed() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("DELIVERED");

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertEquals("DELIVERED", response.getStatus());
    }

    @Test
    void updateOrderStatus_withNonExistentOrder_shouldThrowOrderNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PROCESSING");

        assertThrows(OrderNotFoundException.class, () -> {
            orderService.updateOrderStatus(999L, request);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_withInvalidStatus_shouldThrowIllegalArgumentException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("INVALID_STATUS");

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.updateOrderStatus(1L, request);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updateOrderStatus_toSameStatus_shouldBeIdempotent() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus("PENDING");

        OrderResponse response = orderService.updateOrderStatus(1L, request);

        assertEquals("PENDING", response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }
}
