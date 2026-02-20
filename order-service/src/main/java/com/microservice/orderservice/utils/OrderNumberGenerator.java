package com.microservice.orderservice.utils;

import java.util.UUID;

public class OrderNumberGenerator {

    private OrderNumberGenerator() {
        // Private constructor to prevent instantiation
    }

    public static String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
