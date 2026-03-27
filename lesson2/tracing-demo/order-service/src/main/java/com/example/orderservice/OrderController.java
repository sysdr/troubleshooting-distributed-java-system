package com.example.orderservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @GetMapping("/user/{userId}")
    public String getOrdersForUser(@PathVariable String userId) throws InterruptedException {
        logger.info("Received request for orders for user: {}", userId);
        Thread.sleep(100 + (long)(Math.random() * 200));
        String orders = "Order_A, Order_B for user " + userId;
        logger.info("Returning orders for user {}: {}", userId, orders);
        return orders;
    }
}
