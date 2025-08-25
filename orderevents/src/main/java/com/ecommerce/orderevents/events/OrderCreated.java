package com.ecommerce.orderevents.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreated {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private String currency;
    private Instant createdAt;

    private ShippingAddressPayload shippingAddress;
    private List<OrderItemsPayload> orderItems;

    private UUID idempotencyKey;  //comes from order service


    @Data @AllArgsConstructor @NoArgsConstructor @Builder
    public static class ShippingAddressPayload {
        private String street;
        private String city;
        private String state;
        private String zipCode;
        private String country;
    }

    @Data @AllArgsConstructor @NoArgsConstructor @Builder
    public static class OrderItemsPayload {
        private UUID productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
    }


}
