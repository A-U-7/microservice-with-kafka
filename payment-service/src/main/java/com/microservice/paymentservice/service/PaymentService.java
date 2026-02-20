package com.microservice.paymentservice.service;

import com.microservice.paymentservice.dto.OrderEvent;
import com.microservice.paymentservice.dto.PaymentEvent;
import com.microservice.paymentservice.dto.PaymentResponse;
import com.microservice.paymentservice.dto.ProcessPaymentRequest;
import com.microservice.paymentservice.entity.Payment;
import com.microservice.paymentservice.entity.PaymentStatus;
import com.microservice.paymentservice.exception.InvalidPaymentException;
import com.microservice.paymentservice.exception.PaymentNotFoundException;
import com.microservice.paymentservice.repository.PaymentRepository;
import com.microservice.paymentservice.utils.PaymentMapper;
import com.microservice.paymentservice.utils.TransactionIdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    public PaymentResponse processPayment(ProcessPaymentRequest request) {
        log.info("Processing payment for order: {}", request.getOrderNumber());

        if (request.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero");
        }

        // Check if payment already exists for this order
        paymentRepository.findByOrderId(request.getOrderId()).ifPresent(payment -> {
            throw new InvalidPaymentException("Payment already exists for this order");
        });

        String transactionId = TransactionIdGenerator.generateTransactionId();

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .orderNumber(request.getOrderNumber())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.INITIATED)
                .transactionId(transactionId)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment initiated successfully with transaction ID: {}", transactionId);

        // Update status to PROCESSING
        savedPayment.setStatus(PaymentStatus.PROCESSING);
        Payment processingPayment = paymentRepository.save(savedPayment);

        // Simulate payment processing - in reality, call payment gateway
        simulatePaymentProcessing(processingPayment);

        return PaymentMapper.toPaymentResponse(processingPayment);
    }

    public PaymentResponse processPaymentFromEvent(OrderEvent orderEvent) {
        log.info("Processing payment from event for order: {}", orderEvent.getOrderNumber());

        // Check if payment already exists
        if (paymentRepository.findByOrderId(orderEvent.getOrderId()).isPresent()) {
            log.warn("Payment already exists for order: {}", orderEvent.getOrderNumber());
            return null;
        }

        String transactionId = TransactionIdGenerator.generateTransactionId();

        Payment payment = Payment.builder()
                .orderId(orderEvent.getOrderId())
                .orderNumber(orderEvent.getOrderNumber())
                .amount(orderEvent.getTotalAmount())
                .paymentMethod("CREDIT_CARD") // Default method
                .status(PaymentStatus.INITIATED)
                .transactionId(transactionId)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment initiated from event with transaction ID: {}", transactionId);

        // Update status to PROCESSING
        savedPayment.setStatus(PaymentStatus.PROCESSING);
        Payment processingPayment = paymentRepository.save(savedPayment);

        // Simulate payment processing
        simulatePaymentProcessing(processingPayment);

        return PaymentMapper.toPaymentResponse(processingPayment);
    }

    private void simulatePaymentProcessing(Payment payment) {
        // Simulate payment gateway call
        try {
            Thread.sleep(1000); // Simulate processing delay
            
            // Simulate random success/failure
            boolean isSuccessful = Math.random() > 0.1; // 90% success rate

            if (isSuccessful) {
                payment.setStatus(PaymentStatus.SUCCESS);
                Payment successPayment = paymentRepository.save(payment);

                PaymentEvent paymentEvent = PaymentMapper.toPaymentEvent(successPayment, "PAYMENT_SUCCESS");
                kafkaProducerService.sendPaymentCompletedEvent(paymentEvent);
                log.info("Payment successful for order: {}", payment.getOrderNumber());
            } else {
                payment.setStatus(PaymentStatus.FAILED);
                Payment failedPayment = paymentRepository.save(payment);

                PaymentEvent paymentEvent = PaymentMapper.toPaymentEvent(failedPayment, "PAYMENT_FAILED");
                kafkaProducerService.sendPaymentFailedEvent(paymentEvent);
                log.warn("Payment failed for order: {}", payment.getOrderNumber());
            }
        } catch (InterruptedException e) {
            log.error("Error during payment processing", e);
            Thread.currentThread().interrupt();
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
        }
    }

    public PaymentResponse getPaymentById(Long id) {
        log.info("Fetching payment with ID: {}", id);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));

        return PaymentMapper.toPaymentResponse(payment);
    }

    public PaymentResponse getPaymentByOrderId(Long orderId) {
        log.info("Fetching payment for order ID: {}", orderId);

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for order ID: " + orderId));

        return PaymentMapper.toPaymentResponse(payment);
    }

    public PaymentResponse getPaymentByOrderNumber(String orderNumber) {
        log.info("Fetching payment for order number: {}", orderNumber);

        Payment payment = paymentRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found for order number: " + orderNumber));

        return PaymentMapper.toPaymentResponse(payment);
    }

    public List<PaymentResponse> getAllPayments() {
        log.info("Fetching all payments");

        return paymentRepository.findAll()
                .stream()
                .map(PaymentMapper::toPaymentResponse)
                .collect(Collectors.toList());
    }

    public PaymentResponse updatePaymentStatus(Long id, String status) {
        log.info("Updating payment {} status to: {}", id, status);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));

        try {
            PaymentStatus newStatus = PaymentStatus.valueOf(status.toUpperCase());
            payment.setStatus(newStatus);
            Payment updatedPayment = paymentRepository.save(payment);

            PaymentEvent paymentEvent = PaymentMapper.toPaymentEvent(updatedPayment, "PAYMENT_STATUS_UPDATED");
            kafkaProducerService.sendPaymentCompletedEvent(paymentEvent);

            return PaymentMapper.toPaymentResponse(updatedPayment);
        } catch (IllegalArgumentException e) {
            throw new InvalidPaymentException("Invalid payment status: " + status);
        }
    }

    public void deletePayment(Long id) {
        log.info("Deleting payment with ID: {}", id);

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException("Payment not found with ID: " + id));

        paymentRepository.delete(payment);
        log.info("Payment deleted successfully with ID: {}", id);
    }
}
