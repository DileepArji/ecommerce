package com.ecommerce.order_command_service.repository;

import com.ecommerce.order_command_service.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderCommandRepository extends JpaRepository<Order,UUID> {
    Optional<Order>findByIdempotencyKey(UUID idempotencyKey);
}
