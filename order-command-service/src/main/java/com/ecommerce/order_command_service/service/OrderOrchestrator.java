package com.ecommerce.order_command_service.service;


import com.ecommerce.order_command_service.model.InboxEvent;
import com.ecommerce.order_command_service.model.Order;
import com.ecommerce.order_command_service.model.OrderStatus;
import com.ecommerce.order_command_service.model.OutboxEvent;
import com.ecommerce.order_command_service.repository.InboxRepository;
import com.ecommerce.order_command_service.repository.OrderCommandRepository;
import com.ecommerce.order_command_service.repository.OutboxRepository;
import com.ecommerce.orderevents.events.*;
import com.ecommerce.orderevents.jsonmapper.Json;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class OrderOrchestrator {

    private static final Logger logger = LoggerFactory.getLogger(OrderOrchestrator.class);
    @Autowired
    private  OrderCommandRepository orderCommandRepository;
    @Autowired
    private InboxRepository inboxRepository;
    @Autowired
    private OutboxRepository outboxRepository;
    @Autowired
    private Json json;


    @Bean
    public Consumer<Message<String>> paymentEventsIn() {
        return msg -> {
            String raw = msg.getPayload();
            try {
                EventEnvelope<?> eventEnvelope = json.fromJson(raw, EventEnvelope.class);
                if (alreadyProcessed(eventEnvelope.getEventId())) return; // idempotency
                switch (eventEnvelope.getType()) {
                    case "PaymentAuthorized" -> handlePaymentAuthorized(eventEnvelope);
                    case "PaymentDeclined" -> handlePaymentDeclined(eventEnvelope);
                    case "PaymentCaptured" -> handlePaymentCaptured(eventEnvelope);
                    default -> logger.warn("Unknown payment event type: {}", eventEnvelope.getType());
                }
            } catch (Exception e) {
                logger.error("paymentEventsIn processing error", e);
                throw e;
            }
        };
    }

    @Bean
    public Consumer<Message<String>> inventoryEventsIn() {
        return msg -> {
            String raw = msg.getPayload();
            try {
                EventEnvelope<?> eventEnvelope = json.fromJson(raw, EventEnvelope.class);
                if (alreadyProcessed(eventEnvelope.getEventId())) return; // idempotency
                switch (eventEnvelope.getType()) {
                    case "InventoryReserved" -> handleInventoryReserved(eventEnvelope);
                    case "InventoryOutOfStock" -> handleInventoryOutOfStock(eventEnvelope);
                    default -> logger.warn("Unknown inventory event type: {}", eventEnvelope.getType());
                }
            } catch (Exception e) {
                logger.error("inventoryEventsIn processing error", e);
                throw e;
            }
        };
    }

    @Transactional
    private void handlePaymentCaptured(EventEnvelope<?> eventEnvelope) {

        markInbox(eventEnvelope);

        PaymentCaptured paymentCaptured = json.fromJson(json.toJson(eventEnvelope.getPayload()), PaymentCaptured.class);
        logger.info("PaymentCaptured for orderId: {} with paymentId: {}", paymentCaptured.getOrderId(), paymentCaptured.getPaymentId());


    }

    @Transactional
    private void handlePaymentDeclined(EventEnvelope<?> eventEnvelope) {
        markInbox(eventEnvelope);

        PaymentDeclined paymentDeclined = json.fromJson(json.toJson(eventEnvelope.getPayload()), PaymentDeclined.class);
        Order order = orderCommandRepository.findById(paymentDeclined.getOrderId()).orElseThrow();
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderCommandRepository.save(order);

        OrderCancelled orderCancelled =OrderCancelled.builder()
                                                    .orderId(order.getId())
                                                    .reason("Payment Declined: "+paymentDeclined.getReason())
                                                    .build();

        outboxRepository.save(buildOutboxEvent("OrderCancelled",order.getId().toString(),orderCancelled,eventEnvelope));


    }

    @Transactional
    private void handlePaymentAuthorized(EventEnvelope<?> eventEnvelope) {
        markInbox(eventEnvelope);

        PaymentAuthorized paymentAuthorized = json.fromJson(json.toJson(eventEnvelope.getPayload()), PaymentAuthorized.class);
        UUID orderId = paymentAuthorized.getOrderId();

        Order order = orderCommandRepository.findById(orderId).orElseThrow();
        order.setOrderStatus(OrderStatus.PAYMENT_AUTHORIZED);
        order.setPaymentId(paymentAuthorized.getPaymentId());
        orderCommandRepository.save(order);

        InventoryReserveRequested inventoryReserveRequested = InventoryReserveRequested.builder()
                .orderId(orderId)
                .items(
                        order.getOrderItems()
                                .stream()
                                .map(reservedItem ->
                                        InventoryReserveRequested.ReservedItem.builder()
                                                .productId(reservedItem.getProductId())
                                                .quantity(reservedItem.getQuantity())
                                                .build()
                                )
                                .toList()
                )
                .build();


        outboxRepository.save(buildOutboxEvent("InventoryReserveRequested",orderId.toString(),inventoryReserveRequested,eventEnvelope));


    }




    @Transactional
    private void handleInventoryOutOfStock(EventEnvelope<?> eventEnvelope) {
        markInbox(eventEnvelope);

        InventoryOutOfStock inventoryOutOfStock = json.fromJson(json.toJson(eventEnvelope.getPayload()), InventoryOutOfStock.class);
        Order order = orderCommandRepository.findById(inventoryOutOfStock.getOrderId()).orElseThrow();
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderCommandRepository.save(order);

        OrderCancelled orderCancelled =OrderCancelled.builder()
                .orderId(order.getId())
                .reason("Order Cancelled because Inventory was out of stock :"+inventoryOutOfStock.getMissingItems().toString())
                .build();

        outboxRepository.save(buildOutboxEvent("OrderCancelled",order.getId().toString(),orderCancelled,eventEnvelope));

    }

    @Transactional
    private void handleInventoryReserved(EventEnvelope<?> eventEnvelope) {
        markInbox(eventEnvelope);

        InventoryReserved inventoryReserved = json.fromJson(json.toJson(eventEnvelope.getPayload()), InventoryReserved.class);
        Order order = orderCommandRepository.findById(inventoryReserved.getOrderId()).orElseThrow();
        order.setOrderStatus(OrderStatus.INVENTORY_RESERVED);
        orderCommandRepository.save(order);

        OrderConfirmed orderConfirmed = OrderConfirmed.builder()
                                                      .orderId(order.getId())
                                                      .build();

        outboxRepository.save(buildOutboxEvent("OrderConfirmed",order.getId().toString(),orderConfirmed,eventEnvelope));


        PaymentCaptured paymentCaptured = PaymentCaptured.builder()
                .orderId(order.getId())
                .paymentId(order.getPaymentId())
                .build();

        outboxRepository.save(buildOutboxEvent("PaymentCaptureRequested",order.getId().toString(),paymentCaptured,eventEnvelope));
    }


    private boolean alreadyProcessed(String eventId) {
        return inboxRepository.findById(eventId).isPresent();
    }

    private void markInbox(EventEnvelope<?> env) {
        inboxRepository.save(InboxEvent.builder()
                .eventId(env.getEventId())
                .consumerName("OrderMS")
                .receivedAt(Instant.now())
                .build());
    }

    private <T> EventEnvelope<T> baseEnvelope(String eventType,String aggregateId,T payload, EventEnvelope<?>parent)
    {
        return EventEnvelope.<T>builder()
                .eventId(UUID.randomUUID().toString())
                .type(eventType)
                .occurredAt(Instant.now())

                .aggregateType("Order")
                .aggregateId(aggregateId)
                .payload(payload)
                .correlationId(parent.getCorrelationId())
                .idempotencyKey(parent.getIdempotencyKey())
                .build();
    }

    private OutboxEvent buildOutboxEvent(String eventType, String aggregateId, Object payload, EventEnvelope<?> parent) {

        var eventEnvelope = baseEnvelope(eventType, aggregateId, payload, parent);

        return OutboxEvent.builder()
                .aggregateId(aggregateId)
                .aggregateType("Order")
                .eventType(eventType)
                .payload(json.toJson(eventEnvelope))
                .processed(false)
                .correlationId(parent.getCorrelationId())
                .idempotencyKey(parent.getIdempotencyKey())
                .build();
    }


}
