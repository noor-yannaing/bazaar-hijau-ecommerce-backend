package com.bazaarhijau.backend.repository;

import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
  List<CustomerOrder> findByCustomer(User customer);
  List<CustomerOrder> findBySeller(Seller seller);

  @Query("""
    select o from CustomerOrder o
      left join fetch o.customer
      left join fetch o.seller
      left join fetch o.product
    where o.customer.id = :customerId
    order by o.createdAt desc
  """)
  List<CustomerOrder> findCustomerOrdersWithDetails(@Param("customerId") Long customerId);

  @Query("""
    select o from CustomerOrder o
      left join fetch o.customer
      left join fetch o.seller
      left join fetch o.product
    where o.seller.id = :sellerId
    order by o.createdAt desc
  """)
  List<CustomerOrder> findSellerOrdersWithDetails(@Param("sellerId") Long sellerId);

  @Query("""
    select o from CustomerOrder o
      left join fetch o.customer
      left join fetch o.seller
      left join fetch o.product
    where o.id = :id
  """)
  Optional<CustomerOrder> findByIdWithDetails(@Param("id") Long id);

  long countBySeller(Seller seller);
  long countBySellerAndStatus(Seller seller, OrderStatus status);
}
