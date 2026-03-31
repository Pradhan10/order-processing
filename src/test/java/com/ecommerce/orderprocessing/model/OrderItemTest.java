package com.ecommerce.orderprocessing.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void shouldCreateOrderItemWithRequiredFields() {
        OrderItem item = new OrderItem();
        item.setProductName("Laptop");
        item.setQuantity(2);
        item.setUnitPrice(999.99);
        
        assertNotNull(item);
        assertEquals("Laptop", item.getProductName());
        assertEquals(2, item.getQuantity());
        assertEquals(999.99, item.getUnitPrice(), 0.01);
    }

    @Test
    void shouldCalculateTotalPrice() {
        OrderItem item = new OrderItem();
        item.setProductName("Mouse");
        item.setQuantity(3);
        item.setUnitPrice(25.50);
        
        assertEquals(76.50, item.getTotalPrice(), 0.01);
    }

    @Test
    void shouldHaveOrderReference() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        
        OrderItem item = new OrderItem();
        item.setProductName("Keyboard");
        item.setQuantity(1);
        item.setUnitPrice(75.0);
        item.setOrder(order);
        
        assertNotNull(item.getOrder());
        assertEquals(order, item.getOrder());
    }

    @Test
    void shouldHandleZeroQuantity() {
        OrderItem item = new OrderItem();
        item.setProductName("Product");
        item.setQuantity(0);
        item.setUnitPrice(10.0);
        
        assertEquals(0.0, item.getTotalPrice(), 0.01);
    }
}
