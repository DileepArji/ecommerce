package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.mapper.OrderMapper;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.model.OrderStatus;
import com.ecommerce.orderservice.repository.OrderQueryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    private static final int DEFAULT_PAGE_SIZE =10;
    private final OrderQueryRepository orderQueryRepository;
    @Autowired
    public OrderService(OrderQueryRepository orderQueryRepository) {
        this.orderQueryRepository = orderQueryRepository;
    }

    public List<OrderDTO> getAllOrders()
    {
        List<Order> orders= orderQueryRepository.findAll();
        return orders.stream()
                .map(OrderMapper::toDto)
                .collect(Collectors.toList());
    }

    public OrderDTO getOrderById(String orderIdStr) {
        UUID orderId = UUID.fromString(orderIdStr);
        return orderQueryRepository.findById(orderId)
                .map(OrderMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }

    public Page<OrderDTO> getUserOrders(String userIdStr, String status, LocalDate startDate, LocalDate endDate, Integer pageNo, Integer size) {

        //userId is fetched from the JWT token, so it is always present
        UUID userId = UUID.fromString(userIdStr);
        Pageable pageable = PageRequest.of(
                pageNo != null ? pageNo : 0,
                (size != null && size > 0) ? size : DEFAULT_PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );


        Specification<Order> spec = OrderSpecifications.hasUserId(userId);
        if (status != null && !status.isEmpty()) {
            spec = spec.and(OrderSpecifications.hasStatus(OrderStatus.valueOf(status)));
        }
        if(startDate != null && endDate != null) {
            Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant endInstant = endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusMillis(1);
            spec = spec.and(OrderSpecifications.createdBetween(startInstant, endInstant));
        }

        Page<Order> orderPage = orderQueryRepository.findAll(spec, pageable);
        return orderPage.map(OrderMapper::toDto);

    }



}
