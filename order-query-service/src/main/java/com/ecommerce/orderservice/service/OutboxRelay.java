package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.model.OutboxEvent;
import com.ecommerce.orderservice.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxRelay {

    @Autowired
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    private String topicFor(String eventType){
        return switch (eventType)
        {
            case "OrderCreated",
                 "OrderConfirmed",
                 "OrderCancelled",
                 "PaymentAuthorizationRequested",
                 "InventoryReserveRequested",
                 "PaymentCaptureRequested" -> "order.events";
            default -> "order.events";
        };
    }

    public void publishBatch(){
        List<OutboxEvent> batch =outboxRepository.findBatchForUpdate(100);
        for (OutboxEvent event : batch) {
            String topic = topicFor(event.getEventType());
            kafkaTemplate.send(topic, event.getPayload(),event.getAggregateId());
            event.setProcessed(true);
            outboxRepository.save(event);

        }
    }
}
