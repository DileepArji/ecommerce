package com.ecommerce.order_command_service.service;


import com.ecommerce.order_command_service.dto.OrderRequestDTO;
import com.ecommerce.order_command_service.dto.OrderResponseDTO;
import com.ecommerce.order_command_service.mapper.OrderItemMapper;
import com.ecommerce.order_command_service.mapper.OrderMapper;
import com.ecommerce.order_command_service.mapper.OrderToOutboxMapper;
import com.ecommerce.order_command_service.model.Order;
import com.ecommerce.order_command_service.model.OrderStatus;
import com.ecommerce.order_command_service.model.OutboxEvent;
import com.ecommerce.order_command_service.repository.OrderCommandRepository;
import com.ecommerce.order_command_service.repository.OrderItemRepository;
import com.ecommerce.order_command_service.repository.OutboxRepository;
import com.ecommerce.orderevents.events.EventEnvelope;
import com.ecommerce.orderevents.events.OrderCreated;
import com.ecommerce.orderevents.jsonmapper.Json;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderCommandService {

    private static final Logger logger = LoggerFactory.getLogger(OrderCommandService.class);

    @Autowired
    private OrderCommandRepository orderCommandRepository;
    @Autowired
    private OutboxRepository outboxRepository;
    @Autowired
    private OrderToOutboxMapper orderToOutboxMapper;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private Json json;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO orderRequestDTO) {

        orderCommandRepository.findByIdempotencyKey(UUID.fromString(orderRequestDTO.getIdempotencyKey()))
                              .ifPresent(existingOrder -> {
                                        throw new IllegalArgumentException("Order with the same idempotency key already exists: " + existingOrder.getId());
                                });

        UUID orderId = UUID.randomUUID();
        Order order = OrderMapper.toEntity(orderRequestDTO);
        order.setId(orderId);
        order.setOrderStatus(OrderStatus.PENDING);
        orderCommandRepository.save(order);

        var orderItems = orderRequestDTO.getOrderItems()
                                 .stream()
                                 .map(OrderItemMapper::toEntity)
                                 .peek(orderItem -> orderItem.setOrder(order))
                                 .toList();
        orderItemRepository.saveAll(orderItems);
        order.setOrderItems(orderItems);


        logger.info("Order created with ID: {}", order.getId());

        OrderCreated orderCreated = createOrderEvent(order);
        EventEnvelope<OrderCreated> eventEnvelope = wrapEvent(orderCreated);
        String payload = json.toJson(eventEnvelope);

        OutboxEvent outboxEvent = orderToOutboxMapper.toOutboxEvent(order,
                "OrderCreated",
                payload,
                eventEnvelope.getCorrelationId());
        outboxRepository.save(outboxEvent);
        return OrderMapper.toResponseDto(order);
    }



    private OrderCreated createOrderEvent(Order order) {
        return OrderCreated.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .createdAt(order.getCreatedAt())
                .shippingAddress(
                        OrderCreated.ShippingAddressPayload.builder()
                                .street(order.getShippingAddress().getStreet())
                                .city(order.getShippingAddress().getCity())
                                .state(order.getShippingAddress().getState())
                                .zipCode(order.getShippingAddress().getZipCode())
                                .country(order.getShippingAddress().getCountry())
                                .build()
                )
                .orderItems(
                        order.getOrderItems().stream()
                                .map(item -> OrderCreated.OrderItemsPayload.builder()
                                        .productId(item.getProductId())
                                        .productName(item.getProductName())
                                        .quantity(item.getQuantity())
                                        .price(item.getPrice())
                                        .build())
                                .toList()
                )
                .idempotencyKey(order.getIdempotencyKey())
                .build();
    }

    private EventEnvelope<OrderCreated> wrapEvent(OrderCreated orderCreated) {
        return EventEnvelope.<OrderCreated>builder()
                .eventId(UUID.randomUUID().toString())
                .type("OrderCreated")
                .occurredAt(orderCreated.getCreatedAt())
                .aggregateType("Order")
                .aggregateId(orderCreated.getOrderId().toString())
                .payload(orderCreated)
                .correlationId(UUID.randomUUID().toString())
                .idempotencyKey(orderCreated.getIdempotencyKey().toString())
                .build();
    }





}






