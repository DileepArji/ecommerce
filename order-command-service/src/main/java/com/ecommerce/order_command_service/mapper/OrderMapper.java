package com.ecommerce.order_command_service.mapper;

import com.ecommerce.order_command_service.dto.OrderRequestDTO;
import com.ecommerce.order_command_service.dto.OrderResponseDTO;
import com.ecommerce.order_command_service.dto.PaymentDTO;
import com.ecommerce.order_command_service.model.Order;
import com.ecommerce.order_command_service.model.OrderStatus;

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

    public static OrderResponseDTO toResponseDto(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId().toString())
                .userId(order.getUserId().toString())
                .orderStatus(order.getOrderStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .createdAt(formatInstant(order.getCreatedAt()))
                .shippingAddressDTO(ShippingAddressMapper.toDto(order.getShippingAddress()))
                .orderItems(order.getOrderItems().stream()
                                        .map(OrderItemMapper::toDto)
                                        .collect(Collectors.toList()))
                .paymentDTO(PaymentDTO.builder()
                                      .paymentId(order.getPaymentId().toString())
                                      .build())
                .idempotencyKey(order.getIdempotencyKey().toString())
                .build();
    }

    public static Order toEntity(OrderRequestDTO orderRequestDTO) {
        Order order = new Order();

        //setOrderId by generating a new UUID but not here

        order.setUserId(UUID.fromString(orderRequestDTO.getUserId()));
        order.setTotalAmount(orderRequestDTO.getTotalAmount());
        order.setCurrency(orderRequestDTO.getCurrency());
        // createdAt is managed by @CreationTimestamp, don’t set manually

        order.setShippingAddress(ShippingAddressMapper.toEntity(orderRequestDTO.getShippingAddressDTO()));

        if (orderRequestDTO.getOrderItems() != null) {
            order.setOrderItems(orderRequestDTO.getOrderItems().stream()
                    .map(OrderItemMapper::toEntity)
                    .collect(Collectors.toList()));
        }

        order.setPaymentId(UUID.fromString(orderRequestDTO.getPaymentId()));
        order.setIdempotencyKey(UUID.fromString(orderRequestDTO.getIdempotencyKey()));

        return order;
    }
}
