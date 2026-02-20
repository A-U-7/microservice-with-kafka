# API Testing Guide

This document provides detailed information for testing the microservices using curl, Postman, or any REST client.

## Prerequisites

- Both services should be running
- Order Service: `http://localhost:8080`
- Payment Service: `http://localhost:8081`

## Order Service API

### 1. Create Order

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "totalAmount": 500.00,
    "orderNumber": "ORD-001"
  }'
```

**Response:**
```json
{
  "id": 1,
  "orderNumber": "ORD-001",
  "customerId": 1,
  "totalAmount": 500.00,
  "status": "PENDING",
  "paymentId": null,
  "createdAt": "2024-02-20T10:30:45.123456",
  "updatedAt": "2024-02-20T10:30:45.123456"
}
```

### 2. Get Order by ID

**Request:**
```bash
curl -X GET http://localhost:8080/api/v1/orders/1
```

**Response:**
```json
{
  "id": 1,
  "orderNumber": "ORD-001",
  "customerId": 1,
  "totalAmount": 500.00,
  "status": "PENDING",
  "paymentId": null,
  "createdAt": "2024-02-20T10:30:45.123456",
  "updatedAt": "2024-02-20T10:30:45.123456"
}
```

### 3. Get Order by Order Number

**Request:**
```bash
curl -X GET http://localhost:8080/api/v1/orders/order-number/ORD-001
```

### 4. Get Orders by Customer ID

**Request:**
```bash
curl -X GET http://localhost:8080/api/v1/orders/customer/1
```

**Response:**
```json
[
  {
    "id": 1,
    "orderNumber": "ORD-001",
    "customerId": 1,
    "totalAmount": 500.00,
    "status": "PENDING",
    "paymentId": null,
    "createdAt": "2024-02-20T10:30:45.123456",
    "updatedAt": "2024-02-20T10:30:45.123456"
  }
]
```

### 5. Get All Orders

**Request:**
```bash
curl -X GET http://localhost:8080/api/v1/orders
```

### 6. Update Order Status

**Request:**
```bash
curl -X PUT "http://localhost:8080/api/v1/orders/1/status?status=CONFIRMED"
```

**Status Options:**
- PENDING
- CONFIRMED
- PROCESSING
- SHIPPED
- DELIVERED
- CANCELLED

### 7. Initiate Payment

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/orders/1/initiate-payment
```

This publishes a `payment-initiated` event to Kafka.

### 8. Delete Order

**Request:**
```bash
curl -X DELETE http://localhost:8080/api/v1/orders/1
```

---

## Payment Service API

### 1. Process Payment

**Request:**
```bash
curl -X POST http://localhost:8081/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "orderNumber": "ORD-001",
    "amount": 500.00,
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Response:**
```json
{
  "id": 1,
  "orderId": 1,
  "orderNumber": "ORD-001",
  "amount": 500.00,
  "status": "PROCESSING",
  "paymentMethod": "CREDIT_CARD",
  "transactionId": "TXN-1708432245123-A1B2C3D4",
  "createdAt": "2024-02-20T10:30:45.123456",
  "updatedAt": "2024-02-20T10:30:45.123456"
}
```

### 2. Get Payment by ID

**Request:**
```bash
curl -X GET http://localhost:8081/api/v1/payments/1
```

### 3. Get Payment by Order ID

**Request:**
```bash
curl -X GET http://localhost:8081/api/v1/payments/order/1
```

### 4. Get Payment by Order Number

**Request:**
```bash
curl -X GET http://localhost:8081/api/v1/payments/order-number/ORD-001
```

### 5. Get All Payments

**Request:**
```bash
curl -X GET http://localhost:8081/api/v1/payments
```

### 6. Update Payment Status

**Request:**
```bash
curl -X PUT "http://localhost:8081/api/v1/payments/1/status?status=SUCCESS"
```

**Status Options:**
- INITIATED
- PROCESSING
- SUCCESS
- FAILED
- REFUNDED

### 7. Delete Payment

**Request:**
```bash
curl -X DELETE http://localhost:8081/api/v1/payments/1
```

---

## Error Responses

### 404 Order Not Found

**Request:**
```bash
curl -X GET http://localhost:8080/api/v1/orders/999
```

**Response:**
```json
{
  "timestamp": "2024-02-20T10:35:45.123456",
  "status": 404,
  "message": "Order not found with ID: 999"
}
```

### 400 Bad Request (Validation Error)

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "totalAmount": -100.00,
    "orderNumber": ""
  }'
```

**Response:**
```json
{
  "timestamp": "2024-02-20T10:36:45.123456",
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "totalAmount": "Total amount must be greater than 0",
    "orderNumber": "Order number cannot be blank"
  }
}
```

### 500 Internal Server Error

**Response:**
```json
{
  "timestamp": "2024-02-20T10:37:45.123456",
  "status": 500,
  "message": "An unexpected error occurred"
}
```

---

## Testing Workflow

### 1. Create an Order
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "totalAmount": 100.00,
    "orderNumber": "TEST-001"
  }'
```
Note the returned `id` (e.g., 1)

### 2. Verify Order Created
```bash
curl -X GET http://localhost:8080/api/v1/orders/1
```

### 3. Initiate Payment
```bash
curl -X POST http://localhost:8080/api/v1/orders/1/initiate-payment
```

### 4. Check Payment in Payment Service
```bash
curl -X GET http://localhost:8081/api/v1/payments/order/1
```

### 5. Update Order Status
```bash
curl -X PUT "http://localhost:8080/api/v1/orders/1/status?status=PROCESSING"
```

### 6. Monitor Kafka Events
Use Kafka UI at `http://localhost:8888` to see the events being published:
- Check `order-created` topic
- Check `payment-initiated` topic
- Check `payment-completed` or `payment-failed` topics

---

## Important Notes

1. **Kafka Event Publishing**: Events are automatically published when:
   - An order is created
   - An order status is updated
   - Payment is initiated, completed, or failed

2. **Payment Processing**: Payment processing is simulated with:
   - ~90% success rate
   - ~10% failure rate
   - 1 second processing delay

3. **Database**: H2 in-memory databases are used:
   - Data is NOT persisted across application restarts
   - Each service has its own database schema

4. **Error Handling**: All endpoints have centralized error handling with:
   - Specific error messages
   - HTTP status codes
   - Timestamp of error occurrence

---

## Postman Collection

You can import these requests into Postman:

### Order Service Collection

**Variables:**
```
{{base_url}} = http://localhost:8080
{{order_id}} = 1
{{order_number}} = ORD-001
{{customer_id}} = 1
```

### Payment Service Collection

**Variables:**
```
{{base_url}} = http://localhost:8081
{{payment_id}} = 1
{{order_id}} = 1
{{order_number}} = ORD-001
```

---

## Tips for Testing

1. **Use jq for pretty printing JSON:**
   ```bash
   curl -X GET http://localhost:8080/api/v1/orders | jq
   ```

2. **Save responses to file:**
   ```bash
   curl -X GET http://localhost:8080/api/v1/orders > response.json
   ```

3. **Include verbose output:**
   ```bash
   curl -v -X GET http://localhost:8080/api/v1/orders
   ```

4. **Monitor service logs:**
   ```bash
   # Terminal 1
   docker-compose logs -f order-service
   
   # Terminal 2
   docker-compose logs -f payment-service
   ```

---

Happy Testing! 🧪
