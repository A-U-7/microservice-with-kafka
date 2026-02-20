package com.microservice.paymentservice.service;

import com.microservice.paymentservice.dto.PaymentEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class KafkaProducerService {

    private static final String PAYMENT_INITIATED_TOPIC = "payment-initiated";
    private static final String PAYMENT_COMPLETED_TOPIC = "payment-completed";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void sendPaymentInitiatedEvent(PaymentEvent paymentEvent) {
        try {
            String message = objectMapper.writeValueAsString(paymentEvent);
            kafkaTemplate.send(PAYMENT_INITIATED_TOPIC, paymentEvent.getOrderNumber(), message);
            log.info("Payment initiated event sent for order: {}", paymentEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send payment initiated event", e);
            throw new RuntimeException("Failed to send payment initiated event", e);
        }
    }

    public void sendPaymentCompletedEvent(PaymentEvent paymentEvent) {
        try {
            String message = objectMapper.writeValueAsString(paymentEvent);
            kafkaTemplate.send(PAYMENT_COMPLETED_TOPIC, paymentEvent.getOrderNumber(), message);
            log.info("Payment completed event sent for order: {}", paymentEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send payment completed event", e);
            throw new RuntimeException("Failed to send payment completed event", e);
        }
    }

    public void sendPaymentFailedEvent(PaymentEvent paymentEvent) {
        try {
            String message = objectMapper.writeValueAsString(paymentEvent);
            kafkaTemplate.send(PAYMENT_FAILED_TOPIC, paymentEvent.getOrderNumber(), message);
            log.info("Payment failed event sent for order: {}", paymentEvent.getOrderNumber());
        } catch (Exception e) {
            log.error("Failed to send payment failed event", e);
            throw new RuntimeException("Failed to send payment failed event", e);
        }
    }
}
