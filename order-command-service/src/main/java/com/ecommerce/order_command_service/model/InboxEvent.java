package com.ecommerce.order_command_service.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "inbox_events")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InboxEvent {
    @Id
    private String eventId;
    private Instant receivedAt;
    private String consumerName;

}
