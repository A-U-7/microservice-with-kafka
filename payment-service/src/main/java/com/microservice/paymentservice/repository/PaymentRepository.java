package com.microservice.paymentservice.repository;

import com.microservice.paymentservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
    Optional<Payment> findByOrderNumber(String orderNumber);
    Optional<Payment> findByTransactionId(String transactionId);
    java.util.List<Payment> findByStatus(String status);
}
