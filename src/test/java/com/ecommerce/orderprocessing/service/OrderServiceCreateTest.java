package com.ecommerce.orderprocessing.service;

import com.ecommerce.orderprocessing.dto.CreateOrderItemRequest;
import com.ecommerce.orderprocessing.dto.CreateOrderRequest;
import com.ecommerce.orderprocessing.dto.OrderResponse;
import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceCreateTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private CreateOrderRequest validRequest;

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
    }

    @Test
    void createOrder_withSingleItem_shouldReturnOrderWithPendingStatus() {
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setCustomerName("John Doe");
        savedOrder.setCustomerEmail("john@example.com");
        savedOrder.setStatus(OrderStatus.PENDING);

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getCustomerName());
        assertEquals("PENDING", response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_withMultipleItems_shouldStoreAllItemsCorrectly() {
        CreateOrderItemRequest item1 = new CreateOrderItemRequest();
        item1.setProductName("Laptop");
        item1.setQuantity(2);
        item1.setUnitPrice(999.99);

        CreateOrderItemRequest item2 = new CreateOrderItemRequest();
        item2.setProductName("Mouse");
        item2.setQuantity(1);
        item2.setUnitPrice(25.50);

        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);

        validRequest.setItems(items);

        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setCustomerName("John Doe");
        savedOrder.setCustomerEmail("john@example.com");
        savedOrder.setStatus(OrderStatus.PENDING);

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(1L);
            return order;
        });

        OrderResponse response = orderService.createOrder(validRequest);

        assertNotNull(response);
        assertEquals(2, response.getItems().size());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_withValidCustomerInfo_shouldPersistCustomerDetails() {
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setCustomerName("Jane Doe");
        savedOrder.setCustomerEmail("jane@example.com");
        savedOrder.setStatus(OrderStatus.PENDING);

        validRequest.setCustomerName("Jane Doe");
        validRequest.setCustomerEmail("jane@example.com");

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(validRequest);

        assertNotNull(response);
        assertEquals("Jane Doe", response.getCustomerName());
        assertEquals("jane@example.com", response.getCustomerEmail());
    }

    @Test
    void createOrder_shouldAutoGenerateUniqueOrderId() {
        Order savedOrder = new Order();
        savedOrder.setId(123L);
        savedOrder.setCustomerName("John Doe");
        savedOrder.setCustomerEmail("john@example.com");
        savedOrder.setStatus(OrderStatus.PENDING);

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(validRequest);

        assertNotNull(response.getId());
        assertEquals(123L, response.getId());
    }

    @Test
    void createOrder_withNullItems_shouldThrowException() {
        validRequest.setItems(null);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validRequest);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_withEmptyItems_shouldThrowException() {
        validRequest.setItems(new ArrayList<>());

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validRequest);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_withNegativeQuantity_shouldThrowException() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(-5);
        item.setUnitPrice(999.99);

        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        validRequest.setItems(items);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validRequest);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_withNegativePrice_shouldThrowException() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(-100.0);

        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        validRequest.setItems(items);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validRequest);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_withZeroQuantity_shouldThrowException() {
        CreateOrderItemRequest item = new CreateOrderItemRequest();
        item.setProductName("Laptop");
        item.setQuantity(0);
        item.setUnitPrice(999.99);

        List<CreateOrderItemRequest> items = new ArrayList<>();
        items.add(item);
        validRequest.setItems(items);

        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validRequest);
        });

        verify(orderRepository, never()).save(any(Order.class));
    }
}
