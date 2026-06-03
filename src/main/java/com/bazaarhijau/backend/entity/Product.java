package com.bazaarhijau.backend.entity;

import com.bazaarhijau.backend.enums.ProductStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name = "products")
public class Product {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false) private String name;
  @Column(length = 3000) private String description;
  @Column(nullable = false) private String category;
  @Column(nullable = false) private BigDecimal price;
  @Column(length = 1000) private String image;
  @Column(length = 1000) private String thumbnail;
  @Column(length = 3000) private String photos;
  @Builder.Default private Integer discount = 0;
  @Builder.Default private boolean discountable = true;
  @Builder.Default private boolean freeShipping = false;
  @Enumerated(EnumType.STRING) @Column(nullable = false) private ProductStatus status;
  @Builder.Default private Double rating = 0.0;
  @Builder.Default private Integer sold = 0;
  @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "seller_id", nullable = false)
  private Seller seller;

  @PrePersist void prePersist(){ createdAt = LocalDateTime.now(); updatedAt = createdAt; }
  @PreUpdate void preUpdate(){ updatedAt = LocalDateTime.now(); }
}
