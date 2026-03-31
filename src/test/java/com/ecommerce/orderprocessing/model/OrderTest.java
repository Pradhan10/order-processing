package com.ecommerce.orderprocessing.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCreateOrderWithRequiredFields() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        
        assertNotNull(order);
        assertEquals("John Doe", order.getCustomerName());
        assertEquals("john@example.com", order.getCustomerEmail());
    }

    @Test
    void shouldHaveDefaultStatusAsPending() {
        Order order = new Order();
        order.setCustomerName("Jane Doe");
        order.setCustomerEmail("jane@example.com");
        
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void shouldAllowSettingCreationTimestamp() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        LocalDateTime now = LocalDateTime.now();
        order.setCreatedAt(now);
        
        assertEquals(now, order.getCreatedAt());
    }

    @Test
    void shouldAllowSettingUpdatedTimestamp() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        LocalDateTime now = LocalDateTime.now();
        order.setUpdatedAt(now);
        
        assertEquals(now, order.getUpdatedAt());
    }

    @Test
    void shouldAllowStatusChange() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PROCESSING);
        
        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }

    @Test
    void shouldSupportCancelledStatus() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.CANCELLED);
        
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void shouldHaveOrderItemsCollection() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        
        assertNotNull(order.getOrderItems());
        assertTrue(order.getOrderItems().isEmpty());
    }

    @Test
    void shouldCalculateTotalAmount() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        
        OrderItem item1 = new OrderItem();
        item1.setProductName("Product 1");
        item1.setQuantity(2);
        item1.setUnitPrice(10.0);
        item1.setOrder(order);
        
        OrderItem item2 = new OrderItem();
        item2.setProductName("Product 2");
        item2.setQuantity(1);
        item2.setUnitPrice(25.0);
        item2.setOrder(order);
        
        order.getOrderItems().add(item1);
        order.getOrderItems().add(item2);
        
        assertEquals(45.0, order.getTotalAmount(), 0.01);
    }
}
