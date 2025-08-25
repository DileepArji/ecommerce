package com.ecommerce.orderevents.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventEnvelope<T>{

    private String eventId;
    private String type;
    private Instant occurredAt;
    private String aggregateType;
    private String aggregateId;
    private T payload;
    private String correlationId;
    private String idempotencyKey;
}
