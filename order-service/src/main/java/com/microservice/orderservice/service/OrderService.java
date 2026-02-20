package com.microservice.orderservice.service;

import com.microservice.orderservice.dto.CreateOrderRequest;
import com.microservice.orderservice.dto.OrderEvent;
import com.microservice.orderservice.dto.OrderResponse;
import com.microservice.orderservice.entity.Order;
import com.microservice.orderservice.entity.OrderStatus;
import com.microservice.orderservice.exception.InvalidOrderException;
import com.microservice.orderservice.exception.OrderNotFoundException;
import com.microservice.orderservice.repository.OrderRepository;
import com.microservice.orderservice.utils.OrderMapper;
import com.microservice.orderservice.utils.OrderNumberGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        if (request.getTotalAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderException("Order amount must be greater than zero");
        }

        Order order = Order.builder()
                .orderNumber(OrderNumberGenerator.generateOrderNumber())
                .customerId(request.getCustomerId())
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());

        // Send Kafka event
        OrderEvent orderEvent = OrderMapper.toOrderEvent(savedOrder, "ORDER_CREATED");
        kafkaProducerService.sendOrderCreatedEvent(orderEvent);

        return OrderMapper.toOrderResponse(savedOrder);
    }

    public OrderResponse getOrderById(Long id) {
        log.info("Fetching order with ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

        return OrderMapper.toOrderResponse(order);
    }

    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order with order number: {}", orderNumber);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with number: " + orderNumber));

        return OrderMapper.toOrderResponse(order);
    }

    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        log.info("Fetching orders for customer: {}", customerId);

        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    public List<OrderResponse> getAllOrders() {
        log.info("Fetching all orders");

        return orderRepository.findAll()
                .stream()
                .map(OrderMapper::toOrderResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse updateOrderStatus(Long id, String status) {
        log.info("Updating order {} status to: {}", id, status);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

        try {
            OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
            order.setStatus(newStatus);
            Order updatedOrder = orderRepository.save(order);

            // Send Kafka event
            OrderEvent orderEvent = OrderMapper.toOrderEvent(updatedOrder, "ORDER_UPDATED");
            kafkaProducerService.sendOrderUpdatedEvent(orderEvent);

            return OrderMapper.toOrderResponse(updatedOrder);
        } catch (IllegalArgumentException e) {
            throw new InvalidOrderException("Invalid order status: " + status);
        }
    }

    public OrderResponse initiatePayment(Long id) {
        log.info("Initiating payment for order ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

        // Send Kafka event to initiate payment
        OrderEvent orderEvent = OrderMapper.toOrderEvent(order, "PAYMENT_INITIATED");
        kafkaProducerService.sendPaymentInitiatedEvent(orderEvent);

        return OrderMapper.toOrderResponse(order);
    }

    public void deleteOrder(Long id) {
        log.info("Deleting order with ID: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));

        orderRepository.delete(order);
        log.info("Order deleted successfully with ID: {}", id);
    }
}
