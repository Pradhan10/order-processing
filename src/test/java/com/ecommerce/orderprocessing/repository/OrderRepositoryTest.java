package com.ecommerce.orderprocessing.repository;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void shouldSaveOrderAndGenerateId() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        
        assertNotNull(savedOrder.getId());
        assertEquals("John Doe", savedOrder.getCustomerName());
    }

    @Test
    void shouldFindOrderById() {
        Order order = new Order();
        order.setCustomerName("Jane Doe");
        order.setCustomerEmail("jane@example.com");
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = entityManager.persistAndFlush(order);
        
        Optional<Order> foundOrder = orderRepository.findById(savedOrder.getId());
        
        assertTrue(foundOrder.isPresent());
        assertEquals("Jane Doe", foundOrder.get().getCustomerName());
    }

    @Test
    void shouldReturnEmptyWhenOrderNotFound() {
        Optional<Order> foundOrder = orderRepository.findById(999L);
        
        assertFalse(foundOrder.isPresent());
    }

    @Test
    void shouldFindAllOrders() {
        Order order1 = new Order();
        order1.setCustomerName("John Doe");
        order1.setCustomerEmail("john@example.com");
        order1.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(order1);
        
        Order order2 = new Order();
        order2.setCustomerName("Jane Doe");
        order2.setCustomerEmail("jane@example.com");
        order2.setStatus(OrderStatus.PROCESSING);
        entityManager.persistAndFlush(order2);
        
        List<Order> orders = orderRepository.findAll();
        
        assertEquals(2, orders.size());
    }

    @Test
    void shouldFindOrdersByStatus() {
        Order order1 = new Order();
        order1.setCustomerName("John Doe");
        order1.setCustomerEmail("john@example.com");
        order1.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(order1);
        
        Order order2 = new Order();
        order2.setCustomerName("Jane Doe");
        order2.setCustomerEmail("jane@example.com");
        order2.setStatus(OrderStatus.PROCESSING);
        entityManager.persistAndFlush(order2);
        
        Order order3 = new Order();
        order3.setCustomerName("Bob Smith");
        order3.setCustomerEmail("bob@example.com");
        order3.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(order3);
        
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        
        assertEquals(2, pendingOrders.size());
        assertTrue(pendingOrders.stream().allMatch(o -> o.getStatus() == OrderStatus.PENDING));
    }

    @Test
    void shouldFindPendingOrdersOlderThanSpecifiedTime() {
        LocalDateTime now = LocalDateTime.now();
        
        Order oldOrder = new Order();
        oldOrder.setCustomerName("Old Order");
        oldOrder.setCustomerEmail("old@example.com");
        oldOrder.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(oldOrder);
        entityManager.clear();
        
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Order recentOrder = new Order();
        recentOrder.setCustomerName("Recent Order");
        recentOrder.setCustomerEmail("recent@example.com");
        recentOrder.setStatus(OrderStatus.PENDING);
        entityManager.persistAndFlush(recentOrder);
        
        Order processingOrder = new Order();
        processingOrder.setCustomerName("Processing Order");
        processingOrder.setCustomerEmail("processing@example.com");
        processingOrder.setStatus(OrderStatus.PROCESSING);
        entityManager.persistAndFlush(processingOrder);
        entityManager.clear();
        
        LocalDateTime cutoffTime = now.plusNanos(50_000_000);
        List<Order> oldPendingOrders = orderRepository.findByStatusAndCreatedAtBefore(
                OrderStatus.PENDING, cutoffTime);
        
        assertEquals(1, oldPendingOrders.size());
        assertEquals("Old Order", oldPendingOrders.get(0).getCustomerName());
    }

    @Test
    void shouldUpdateOrderStatus() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = entityManager.persistAndFlush(order);
        entityManager.clear();
        
        savedOrder.setStatus(OrderStatus.PROCESSING);
        orderRepository.save(savedOrder);
        
        Order updatedOrder = entityManager.find(Order.class, savedOrder.getId());
        assertEquals(OrderStatus.PROCESSING, updatedOrder.getStatus());
    }

    @Test
    void shouldDeleteOrder() {
        Order order = new Order();
        order.setCustomerName("John Doe");
        order.setCustomerEmail("john@example.com");
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = entityManager.persistAndFlush(order);
        Long orderId = savedOrder.getId();
        
        orderRepository.delete(savedOrder);
        entityManager.flush();
        
        Optional<Order> deletedOrder = orderRepository.findById(orderId);
        assertFalse(deletedOrder.isPresent());
    }
}
