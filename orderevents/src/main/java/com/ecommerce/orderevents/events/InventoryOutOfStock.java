package com.ecommerce.orderevents.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryOutOfStock {

    private UUID orderId;
    private List<MissingItem> missingItems;

    @Data@AllArgsConstructor@NoArgsConstructor@Builder
    public static class MissingItem {
        private UUID productId;
        private Integer requestedQuantity;
        private Integer availableQuantity;
    }
}
