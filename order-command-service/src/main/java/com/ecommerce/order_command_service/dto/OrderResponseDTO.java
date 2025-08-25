package com.ecommerce.order_command_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponseDTO {
    private String id;
    @NotBlank
    private String userId;
    @NotNull
    @Pattern(regexp="^(PENDING|PROCESSING|SHIPPED|DELIVERED|CANCELLED)$", message = "Status must be a valid order status")
    private String orderStatus;
    @Positive
    private BigDecimal totalAmount;

    @NotBlank
    @Pattern(
            regexp = "^[A-Z]{3}$",
            message = "Currency must be a valid 3-letter ISO code (e.g., USD, EUR, INR)"
    )
    @NotBlank
    private String currency;
    @NotNull
    private String createdAt;
    @Valid
    private ShippingAddressDTO shippingAddressDTO;
    @Valid
    @Size(min = 1, message = "Order must contain at least one item")
    private List<OrderItemDTO> orderItems;
    @Valid
    @NotNull
    private PaymentDTO paymentDTO;
    @NotBlank
    private String idempotencyKey;

}
