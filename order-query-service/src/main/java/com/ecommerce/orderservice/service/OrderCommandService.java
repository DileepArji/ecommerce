package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.dto.OrderDTO;
import com.ecommerce.orderservice.mapper.OrderMapper;
import com.ecommerce.orderservice.mapper.OrderToOutboxMapper;
import com.ecommerce.orderservice.model.Order;
import com.ecommerce.orderservice.model.OutboxEvent;
import com.ecommerce.orderservice.repository.OrderQueryRepository;
import com.ecommerce.orderservice.repository.OutboxRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderCommandService {

    private static final Logger logger = LoggerFactory.getLogger(OrderCommandService.class);

    @Autowired
    private OrderQueryRepository orderQueryRepository;
    @Autowired
    private OutboxRepository outboxRepository;
    @Autowired
    private OrderToOutboxMapper orderToOutboxMapper;

    @Transactional
    public Order createOrder(OrderDTO orderDTO) {

        Order order= OrderMapper.toEntity(orderDTO);
        orderQueryRepository.save(order);
        logger.info("Order created with ID: {}", order.getId());

        OutboxEvent outboxEvent = orderToOutboxMapper.toOutboxEvent(order);
        outboxRepository.save(outboxEvent);
        logger.debug("Outbox event created for Order ID: {}", order.getId());
        return order;
    }



}
