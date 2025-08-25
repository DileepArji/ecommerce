package com.ecommerce.order_command_service.repository;

import com.ecommerce.order_command_service.model.OutboxEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent,Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query( value= """
                SELECT * FROM outbox_events
                WHERE processed = false
                ORDER BY created_at ASC
                LIMIT :limit
                FOR UPDATE SKIP LOCKED
                """, nativeQuery = true)
    public List<OutboxEvent> findBatchForUpdate(@Param("limit") int limit);
}
