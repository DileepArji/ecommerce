package com.ecommerce.order_command_service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentDTO {
    private String paymentId;
}
