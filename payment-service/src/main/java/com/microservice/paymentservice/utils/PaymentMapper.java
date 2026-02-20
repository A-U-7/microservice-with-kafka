package com.microservice.paymentservice.utils;

import com.microservice.paymentservice.dto.PaymentEvent;
import com.microservice.paymentservice.dto.PaymentResponse;
import com.microservice.paymentservice.entity.Payment;

public class PaymentMapper {

    private PaymentMapper() {
        // Private constructor to prevent instantiation
    }

    public static PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .orderNumber(payment.getOrderNumber())
                .amount(payment.getAmount())
                .status(payment.getStatus().name())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    public static PaymentEvent toPaymentEvent(Payment payment, String eventType) {
        return PaymentEvent.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .orderNumber(payment.getOrderNumber())
                .amount(payment.getAmount())
                .paymentStatus(payment.getStatus().name())
                .transactionId(payment.getTransactionId())
                .eventType(eventType)
                .eventTimestamp(payment.getUpdatedAt())
                .build();
    }
}
