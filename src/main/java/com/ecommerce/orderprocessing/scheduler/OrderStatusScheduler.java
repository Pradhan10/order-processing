package com.ecommerce.orderprocessing.scheduler;

import com.ecommerce.orderprocessing.model.Order;
import com.ecommerce.orderprocessing.model.OrderStatus;
import com.ecommerce.orderprocessing.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderStatusScheduler {

    private static final Logger logger = LoggerFactory.getLogger(OrderStatusScheduler.class);

    @Autowired
    private OrderRepository orderRepository;

    @Scheduled(fixedRate = 300000)
    public void updatePendingOrders() {
        logger.info("Running scheduled job to update PENDING orders to PROCESSING");

        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        List<Order> oldPendingOrders = orderRepository.findByStatusAndCreatedAtBefore(
                OrderStatus.PENDING, fiveMinutesAgo);

        logger.info("Found {} PENDING orders older than 5 minutes", oldPendingOrders.size());

        for (Order order : oldPendingOrders) {
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
            logger.debug("Updated order {} to PROCESSING status", order.getId());
        }

        logger.info("Completed scheduled job. Updated {} orders to PROCESSING", oldPendingOrders.size());
    }
}
