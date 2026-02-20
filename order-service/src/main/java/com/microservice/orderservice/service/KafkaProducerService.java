package com.microservice.orderservice.service;

import com.microservice.orderservice.dto.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerService {

    private static final String ORDER_CREATED_TOPIC = "order-created";
    private static final String ORDER_UPDATED_TOPIC = "order-updated";
    private static final String PAYMENT_INITIATED_TOPIC = "payment-initiated";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendOrderCreatedEvent(OrderEvent orderEvent) {
        try {
            String message = objectMapper.writeValueAsString(orderEvent);
            kafkaTemplate.send(ORDER_CREATED_TOPIC, orderEvent.getOrderNumber(), message);
            log.info("Order created event sent for order: {}", orderEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send order created event", e);
            throw new RuntimeException("Failed to send order created event", e);
        }
    }

    public void sendOrderUpdatedEvent(OrderEvent orderEvent) {
        try {
            String message = objectMapper.writeValueAsString(orderEvent);
            kafkaTemplate.send(ORDER_UPDATED_TOPIC, orderEvent.getOrderNumber(), message);
            log.info("Order updated event sent for order: {}", orderEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send order updated event", e);
            throw new RuntimeException("Failed to send order updated event", e);
        }
    }

    public void sendPaymentInitiatedEvent(OrderEvent orderEvent) {
        try {
            String message = objectMapper.writeValueAsString(orderEvent);
            kafkaTemplate.send(PAYMENT_INITIATED_TOPIC, orderEvent.getOrderNumber(), message);
            log.info("Payment initiated event sent for order: {}", orderEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send payment initiated event", e);
            throw new RuntimeException("Failed to send payment initiated event", e);
        }
    }
}
