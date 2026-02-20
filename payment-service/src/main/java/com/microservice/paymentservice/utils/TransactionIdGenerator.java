package com.microservice.paymentservice.utils;

import java.util.UUID;

public class TransactionIdGenerator {

    private TransactionIdGenerator() {
        // Private constructor to prevent instantiation
    }

    public static String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
