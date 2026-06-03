package com.bazaarhijau.backend.entity;

import com.bazaarhijau.backend.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "customer_orders")
public class CustomerOrder {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "customer_id", nullable = false) private User customer;
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "seller_id", nullable = false) private Seller seller;
  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "product_id", nullable = false) private Product product;
  @Column(nullable = false) private Integer qty;
  @Column(nullable = false) private BigDecimal total;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private OrderStatus status;
  @Column(length = 1000) private String address;
  @Column(nullable = false, length = 40) private String paymentMethod;
  @Column(length = 1000) private String paymentProof;
  @Column(nullable = false, length = 40) private String paymentStatus;
  @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @PrePersist void prePersist(){ createdAt = LocalDateTime.now(); updatedAt = createdAt; }
  @PreUpdate void preUpdate(){ updatedAt = LocalDateTime.now(); }
}
