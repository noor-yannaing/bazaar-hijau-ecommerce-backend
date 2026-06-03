package com.bazaarhijau.backend.repository;

import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.ProductStatus;
import com.bazaarhijau.backend.enums.SellerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ProductRepository extends JpaRepository<Product, Long> {
  List<Product> findByStatus(ProductStatus status);

  @Query("""
    select p from Product p
      join fetch p.seller s
    where p.status = :status
      and s.status = :sellerStatus
      and s.verified = :sellerVerified
    order by p.createdAt desc
  """)
  List<Product> findPublicProductsWithSeller(@Param("status") ProductStatus status, @Param("sellerStatus") SellerStatus sellerStatus, @Param("sellerVerified") boolean sellerVerified);

  List<Product> findByStatusAndSellerStatusAndSellerVerified(ProductStatus status, SellerStatus sellerStatus, boolean sellerVerified);
  List<Product> findBySeller(Seller seller);
  List<Product> findBySellerAndStatus(Seller seller, ProductStatus status);

  @Query("""
    select p from Product p
      join fetch p.seller
    where p.seller.id = :sellerId and p.status = :status
    order by p.createdAt desc
  """)
  List<Product> findBySellerIdAndStatusWithSeller(@Param("sellerId") Long sellerId, @Param("status") ProductStatus status);

  long countBySeller(Seller seller);
}
