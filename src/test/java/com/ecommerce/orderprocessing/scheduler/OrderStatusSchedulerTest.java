package com.ecommerce.orderprocessing.scheduler;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrderStatusSchedulerTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderStatusScheduler orderStatusScheduler;

    @Test
    void updatePendingOrders_shouldUpdateOldPendingOrdersToProcessing() {
        Order oldPendingOrder = new Order();
        oldPendingOrder.setId(1L);
        oldPendingOrder.setCustomerName("John Doe");
        oldPendingOrder.setCustomerEmail("john@example.com");
        oldPendingOrder.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.singletonList(oldPendingOrder));

        orderStatusScheduler.updatePendingOrders();

        verify(orderRepository, times(1))
                .findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class));
        verify(orderRepository, times(1)).save(oldPendingOrder);
        assertEquals(OrderStatus.PROCESSING, oldPendingOrder.getStatus());
    }

    @Test
    void updatePendingOrders_shouldUpdateMultiplePendingOrders() {
        Order order1 = new Order();
        order1.setId(1L);
        order1.setStatus(OrderStatus.PENDING);

        Order order2 = new Order();
        order2.setId(2L);
        order2.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(order1, order2));

        orderStatusScheduler.updatePendingOrders();

        verify(orderRepository, times(2)).save(any(Order.class));
        assertEquals(OrderStatus.PROCESSING, order1.getStatus());
        assertEquals(OrderStatus.PROCESSING, order2.getStatus());
    }

    @Test
    void updatePendingOrders_whenNoPendingOrders_shouldNotSaveAnything() {
        when(orderRepository.findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        orderStatusScheduler.updatePendingOrders();

        verify(orderRepository, times(1))
                .findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updatePendingOrders_shouldNotAffectRecentPendingOrders() {
        when(orderRepository.findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        orderStatusScheduler.updatePendingOrders();

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void updatePendingOrders_shouldOnlyQueryPendingStatus() {
        when(orderRepository.findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        orderStatusScheduler.updatePendingOrders();

        verify(orderRepository, times(1))
                .findByStatusAndCreatedAtBefore(eq(OrderStatus.PENDING), any(LocalDateTime.class));
        verify(orderRepository, never()).findByStatus(OrderStatus.PROCESSING);
        verify(orderRepository, never()).findByStatus(OrderStatus.SHIPPED);
        verify(orderRepository, never()).findByStatus(OrderStatus.DELIVERED);
    }
}
