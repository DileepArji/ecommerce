package com.ecommerce.order_command_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name="outbox_events",
        indexes = {
        @Index(name="idx_outbox_processed", columnList="processed, createdAt")
})
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @NotBlank
    private String aggregateId;
    @NotBlank
    private String aggregateType;
    @NotBlank
    private String eventType;

    @Column(name = "payload", columnDefinition = "TEXT")
    @NotNull
    @Lob
    @Basic(fetch= FetchType.LAZY)
    private String payload;

    @Builder.Default
    private Boolean processed = false;
    @CreationTimestamp
    private Instant createdAt;

    private String correlationId;
    @NotBlank
    private String idempotencyKey;    // same as Order.idempotencyKey

    @PrePersist
    void  prePersist() {
        if (processed == null) processed = false;
    }

}
