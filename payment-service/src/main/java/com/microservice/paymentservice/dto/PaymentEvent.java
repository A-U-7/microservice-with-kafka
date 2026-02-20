package com.microservice.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentEvent {

    private Long paymentId;
    private Long orderId;
    private String orderNumber;
    private BigDecimal amount;
    private String paymentStatus;
    private String transactionId;
    private String eventType;
    private LocalDateTime eventTimestamp;
}
