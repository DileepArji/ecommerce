package com.ecommerce.orderservice.repository;

import com.ecommerce.orderservice.model.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxRepository extends JpaRepository<InboxEvent, String> {
}
