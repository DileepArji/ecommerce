package com.ecommerce.orderservice.mapper;

import com.ecommerce.orderservice.dto.OrderItemDTO;
import com.ecommerce.orderservice.model.OrderItem;
import com.ecommerce.orderservice.model.ReturnStatus;


public class OrderItemMapper {
    public static OrderItemDTO toDto(OrderItem orderItem) {
        if (orderItem == null) return null;

        return OrderItemDTO.builder()
                .productId(orderItem.getProductId() != null ? orderItem.getProductId().toString() : null)
                .productName(orderItem.getProductName())
                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .rating(orderItem.getRating())
                .reviewText(orderItem.getReviewText())
                .returnStatus(orderItem.getReturnStatus() != null ? orderItem.getReturnStatus().name() : null)
                .build();
    }


    public static OrderItem toEntity(OrderItemDTO dto) {
        if (dto == null) return null;

        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(dto.getProductId() != null ? java.util.UUID.fromString(dto.getProductId()) : null);
        orderItem.setProductName(dto.getProductName());
        orderItem.setQuantity(dto.getQuantity());
        orderItem.setPrice(dto.getPrice());
        orderItem.setRating(dto.getRating());
        orderItem.setReviewText(dto.getReviewText());
        orderItem.setReturnStatus(dto.getReturnStatus() != null ? ReturnStatus.valueOf(dto.getReturnStatus()) : null);

        return orderItem;
    }
}
