package com.ecommerce.orderprocessing.dto;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderItem;
import com.ecommerce.orderprocessing.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderResponseTest {

    @Test
    void shouldMapOrderToOrderResponse() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        order.addOrderItem(item);
        
        OrderResponse response = OrderResponse.fromOrder(order);
        
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getCustomerName());
        assertEquals("john@example.com", response.getCustomerEmail());
        assertEquals("PENDING", response.getStatus());
        assertEquals(1, response.getItems().size());
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getUpdatedAt());
    }

    @Test
    void shouldCalculateTotalAmount() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        OrderItem item1 = new OrderItem();
        item1.setProductName("Laptop");
        item1.setQuantity(2);
        item1.setUnitPrice(999.99);
        order.addOrderItem(item1);
        
        OrderItem item2 = new OrderItem();
        item2.setProductName("Mouse");
        item2.setQuantity(1);
        item2.setUnitPrice(25.50);
        order.addOrderItem(item2);
        
        OrderResponse response = OrderResponse.fromOrder(order);
        
        assertEquals(2025.48, response.getTotalAmount(), 0.01);
    }

    @Test
    void shouldMapOrderItemsToOrderItemResponses() {
        Order order = new Order();
        order.setId(1L);
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        OrderItem item = new OrderItem();
        item.setId(1L);
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        order.addOrderItem(item);
        
        OrderResponse response = OrderResponse.fromOrder(order);
        
        assertEquals(1, response.getItems().size());
        OrderItemResponse itemResponse = response.getItems().get(0);
        assertEquals(1L, itemResponse.getId());
        assertEquals("Laptop", itemResponse.getProductName());
        assertEquals(2, itemResponse.getQuantity());
        assertEquals(999.99, itemResponse.getUnitPrice(), 0.01);
        assertEquals(1999.98, itemResponse.getTotalPrice(), 0.01);
    }
}
