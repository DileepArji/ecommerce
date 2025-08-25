package com.ecommerce.order_command_service.mapper;

import com.ecommerce.order_command_service.model.Order;
import com.ecommerce.order_command_service.model.OutboxEvent;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class OrderToOutboxMapper {

    // set payload directly in the service layer with the corresponding event via event envelope


    @SneakyThrows
    public OutboxEvent toOutboxEvent(Order order, String evenType, String payload, String correlationId) {
        if (order == null) return null;

        return OutboxEvent.builder()
                .aggregateId(order.getId().toString())
                .aggregateType("Order")
                .eventType(evenType)
                .processed(false)
                .payload(payload)
                .correlationId(correlationId)
                .createdAt(Instant.now())
                .idempotencyKey(order.getIdempotencyKey().toString())
                .build();
    }
}
