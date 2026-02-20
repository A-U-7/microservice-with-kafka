package com.microservice.paymentservice.service;

import com.microservice.paymentservice.dto.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaConsumerService {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "payment-initiated", groupId = "payment-service-group")
    public void consumePaymentInitiatedEvent(String message) {
        try {
            log.info("Received message from payment-initiated topic: {}", message);
            OrderEvent orderEvent = objectMapper.readValue(message, OrderEvent.class);
            log.info("Processing payment for order: {}", orderEvent.getOrderNumber());
            paymentService.processPaymentFromEvent(orderEvent);
        } catch (Exception e) {
            log.error("Error processing payment initiated event", e);
        }
    }

    @KafkaListener(topics = "order-created", groupId = "payment-service-group")
    public void consumeOrderCreatedEvent(String message) {
        try {
            log.info("Received message from order-created topic: {}", message);
            OrderEvent orderEvent = objectMapper.readValue(message, OrderEvent.class);
            log.info("Order created event received for order: {}", orderEvent.getOrderNumber());
            // Optional: Create initial payment record when order is created
        } catch (Exception e) {
            log.error("Error processing order created event", e);
        }
    }
}
