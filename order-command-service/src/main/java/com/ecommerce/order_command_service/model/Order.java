package com.ecommerce.order_command_service.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "orders",
        indexes = {
                @Index(name = "idx_order_userId", columnList = "userId"),
                @Index(name = "idx_order_status", columnList = "orderStatus"),
                @Index(name = "idx_order_createdAt", columnList = "createdAt"),
                @Index(name = "idx_order_idempotencyKey", columnList = "idempotencyKey",unique = true)
        }
)
@Builder
public class Order {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotNull
    private UUID userId;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Valid
    private List<OrderItem> orderItems = new ArrayList<>();

    @NotNull
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    @Positive
    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @NotBlank
    @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a valid 3-letter ISO code")
    private String currency;   //currency added only in Order not in OrderItem to show all ordered items in same currency

    @CreationTimestamp
    private Instant createdAt;

    @Embedded
    private ShippingAddress shippingAddress;

    private UUID paymentId;

    @Column(nullable = false, unique = true,updatable = false)
    private UUID idempotencyKey;

    @PrePersist
    void prePersist() {
        if (orderStatus == null) orderStatus = OrderStatus.PENDING;
    }


}
