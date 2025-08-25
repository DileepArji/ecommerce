package com.ecommerce.order_command_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_items",
        indexes = {
                @Index(name = "idx_order_items_order_id", columnList = "order_id"),
                @Index(name = "idx_order_items_product_id", columnList = "productId")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    private UUID productId;
    @NotBlank
    private String productName;
    @Positive
    @Min(1)
    private Integer quantity;
    @Positive
    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Min(1) @Max(5)
    private Integer rating;
    @Column(length = 2000)
    private String reviewText;
    @CreationTimestamp
    private Instant reviewedAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    private ReturnStatus returnStatus = ReturnStatus.NONE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
}
