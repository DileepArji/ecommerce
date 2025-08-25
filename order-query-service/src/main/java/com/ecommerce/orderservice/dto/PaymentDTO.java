package com.ecommerce.orderservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentDTO {
    private String paymentId;
}
