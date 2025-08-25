package com.ecommerce.orderevents.events;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PaymentAuthorizationRequested {

    private UUID orderId;
    private BigDecimal totalAmount;
    private String currency;
    private String idempotencyKey;


}
