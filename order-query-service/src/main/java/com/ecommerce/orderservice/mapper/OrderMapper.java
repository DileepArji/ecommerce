package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.dto.*;
import com.ecommerce.orderservice.model.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderMapper {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("MMM dd")  // e.g. "Aug 20"
                                                                        .withZone(ZoneId.systemDefault());

    private static String formatInstant(Instant instant) {
        return instant == null ? null : FORMATTER.format(instant);
    }

    public static OrderDTO toDto(Order order) {
        return OrderDTO.builder()
                .id(order.getId().toString())
                .userId(order.getUserId().toString())
                .orderStatus(order.getOrderStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .createdAt(formatInstant(order.getCreatedAt()))
                .shippingAddressDTO(ShippingAddressMapper.toDto(order.getShippingAddress()))
                .items(order.getItems().stream()
                                        .map(OrderItemMapper::toDto)
                                        .collect(Collectors.toList()))
                .paymentDTO(PaymentDTO.builder()
                                      .paymentId(order.getPaymentId().toString())
                                      .build())
                .idempotencyKey(order.getIdempotencyKey().toString())
                .build();
    }

    public static Order toEntity(OrderDTO orderDTO) {
        Order order = new Order();

        if (orderDTO.getId() != null) {
            order.setId(UUID.fromString(orderDTO.getId()));
        }

        order.setUserId(UUID.fromString(orderDTO.getUserId()));
        order.setOrderStatus(OrderStatus.valueOf(orderDTO.getOrderStatus()));
        order.setTotalAmount(orderDTO.getTotalAmount());
        order.setCurrency(orderDTO.getCurrency());
        // createdAt is managed by @CreationTimestamp, don’t set manually

        order.setShippingAddress(ShippingAddressMapper.toEntity(orderDTO.getShippingAddressDTO()));

        if (orderDTO.getItems() != null) {
            order.setItems(orderDTO.getItems().stream()
                    .map(OrderItemMapper::toEntity)
                    .collect(Collectors.toList()));
        }

        order.setPaymentId(UUID.fromString(orderDTO.getPaymentDTO().getPaymentId()));
        order.setIdempotencyKey(UUID.fromString(orderDTO.getIdempotencyKey()));

        return order;
    }
}
