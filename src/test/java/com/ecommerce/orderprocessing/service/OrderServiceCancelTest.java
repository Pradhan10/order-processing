package com.ecommerce.orderprocessing.service;

import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.exception.InvalidOrderStateException;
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
class OrderServiceCancelTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void cancelOrder_withPendingStatus_shouldSucceedAndMarkAsCancelled() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.cancelOrder(1L);

        assertEquals("CANCELLED", response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void cancelOrder_withProcessingStatus_shouldThrowInvalidOrderStateException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PROCESSING);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.cancelOrder(1L);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_withShippedStatus_shouldThrowInvalidOrderStateException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.cancelOrder(1L);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_withDeliveredStatus_shouldThrowInvalidOrderStateException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.cancelOrder(1L);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_withNonExistentOrder_shouldThrowOrderNotFoundException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> {
            orderService.cancelOrder(999L);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_alreadyCancelled_shouldThrowInvalidOrderStateException() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(InvalidOrderStateException.class, () -> {
            orderService.cancelOrder(1L);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_withNullId_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.cancelOrder(null);
        });

        verify(orderRepository, never()).findById(any());
    }
}
