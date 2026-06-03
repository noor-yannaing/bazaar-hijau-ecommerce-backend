package com.bazaarhijau.backend.repository;
import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.SellerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SellerRepository extends JpaRepository<Seller, Long> {
  Optional<Seller> findByOwner(User owner);
  boolean existsByOwner(User owner);
  boolean existsByShopNameIgnoreCase(String shopName);
  Optional<Seller> findByShopNameIgnoreCase(String shopName);
  List<Seller> findByStatus(SellerStatus status);
}
