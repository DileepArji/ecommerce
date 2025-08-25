package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.model.OutboxEvent;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class OrderToOutboxMapper {

    @SneakyThrows
    public OutboxEvent toOutboxEvent(Order order) {
        if (order == null) return null;

        String payload = order.toString();
        String idempotencyKey = UUID.randomUUID().toString();

        return OutboxEvent.builder()
                .aggregateId(order.getId().toString())
                .aggregateType("Order")
                .eventType("OrderCreated")
                .payload(payload)
                .processed(false)
                .createdAt(Instant.now())
                .build();
    }
}
