package com.ecommerce.orderevents.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReserveRequested {

    private UUID orderId;
    private List<ReservedItem> items;

    @Data @AllArgsConstructor @NoArgsConstructor @Builder
    public static class ReservedItem {
        private UUID productId;
        private int quantity;
    }
}
