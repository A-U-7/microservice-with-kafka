package com.microservice.orderservice.utils;

import com.microservice.orderservice.dto.OrderEvent;
import com.microservice.orderservice.dto.OrderResponse;
import com.microservice.orderservice.entity.Order;

public class OrderMapper {

    private OrderMapper() {
        // Private constructor to prevent instantiation
    }

    public static OrderResponse toOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .paymentId(order.getPaymentId())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    public static OrderEvent toOrderEvent(Order order, String eventType) {
        return OrderEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus().name())
                .eventType(eventType)
                .eventTimestamp(order.getUpdatedAt())
                .build();
    }
}
