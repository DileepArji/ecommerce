package com.ecommerce.order_command_service.repository;

import com.ecommerce.order_command_service.model.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InboxRepository extends JpaRepository<InboxEvent, String> {
}
