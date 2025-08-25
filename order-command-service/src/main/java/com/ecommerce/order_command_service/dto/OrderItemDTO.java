package com.ecommerce.order_command_service.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderItemDTO {

    @NotBlank
    private String productId;
    @NotBlank
    private String productName;
    @Positive
    @Min(1)
    private int quantity;
    @Positive
    private BigDecimal price;
    @Min(1) @Max(5)
    private Integer rating;
    @Column(length = 2000)
    private String reviewText;
    @NotBlank
    @Pattern(regexp = "NONE|REQUESTED|APPROVED|REJECTED|COMPLETED|EXCHANGED", message = "ReturnStatus must be a valid Return status")
    private String returnStatus;



}
