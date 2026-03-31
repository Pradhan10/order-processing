package com.ecommerce.orderprocessing.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void shouldHavePendingStatus() {
        OrderStatus status = OrderStatus.PENDING;
        assertNotNull(status);
        assertEquals("PENDING", status.name());
    }

    @Test
    void shouldHaveProcessingStatus() {
        OrderStatus status = OrderStatus.PROCESSING;
        assertNotNull(status);
        assertEquals("PROCESSING", status.name());
    }

    @Test
    void shouldHaveShippedStatus() {
        OrderStatus status = OrderStatus.SHIPPED;
        assertNotNull(status);
        assertEquals("SHIPPED", status.name());
    }

    @Test
    void shouldHaveDeliveredStatus() {
        OrderStatus status = OrderStatus.DELIVERED;
        assertNotNull(status);
        assertEquals("DELIVERED", status.name());
    }

    @Test
    void shouldHaveCancelledStatus() {
        OrderStatus status = OrderStatus.CANCELLED;
        assertNotNull(status);
        assertEquals("CANCELLED", status.name());
    }

    @Test
    void shouldBeAbleToCompareStatuses() {
        OrderStatus pending = OrderStatus.PENDING;
        OrderStatus processing = OrderStatus.PROCESSING;
        
        assertNotEquals(pending, processing);
        assertEquals(OrderStatus.PENDING, pending);
    }
}
