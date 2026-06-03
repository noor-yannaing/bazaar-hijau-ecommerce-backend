package com.bazaarhijau.backend.entity;

import com.bazaarhijau.backend.enums.SellerStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "sellers", uniqueConstraints = {
  @UniqueConstraint(columnNames = "shop_name"), @UniqueConstraint(columnNames = "user_id")
})
public class Seller {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(name = "shop_name", nullable = false, unique = true) private String shopName;
  private String ownerName;
  private String email;
  @Column(nullable = false) private String phone;
  @Column(nullable = false) private String country;
  @Column(nullable = false) private String state;
  @Column(nullable = false) private String category;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private SellerStatus status;
  private boolean verified;
  @Column(length = 2000) private String story;
  @Column(length = 1000) private String logo;
  @Column(length = 1000) private String banner;
  @Column(length = 1000) private String bankQrCode;
  @Builder.Default private BigDecimal revenue = BigDecimal.ZERO;
  @Builder.Default private Integer totalOrders = 0;
  @Builder.Default private Integer totalProducts = 0;
  @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime approvedAt;
  private LocalDateTime rejectedAt;

  @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false, unique = true)
  private User owner;

  @PrePersist void prePersist(){ createdAt = LocalDateTime.now(); updatedAt = createdAt; }
  @PreUpdate void preUpdate(){ updatedAt = LocalDateTime.now(); }
}
