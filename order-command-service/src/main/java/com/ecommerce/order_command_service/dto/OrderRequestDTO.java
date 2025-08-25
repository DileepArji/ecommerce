package com.ecommerce.order_command_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequestDTO {

    @NotBlank
    private String userId;
    @Positive
    private BigDecimal totalAmount;
    @NotBlank
    @Pattern(
            regexp = "^[A-Z]{3}$",
            message = "Currency must be a valid 3-letter ISO code (e.g., USD, EUR, INR)"
    )
    @NotBlank
    private String currency;
    @Valid
    private ShippingAddressDTO shippingAddressDTO;
    @Valid
    @Size(min = 1, message = "Order must contain at least one item")
    private List<OrderItemDTO> orderItems;
    @Valid
    @NotNull
    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Idempotency key must be a valid UUID"
    )
    private String paymentId;
    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Idempotency key must be a valid UUID"
    )
    @NotNull
    private String idempotencyKey;


}
