package com.bazaarhijau.backend.config;

import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.*;
import com.bazaarhijau.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration @RequiredArgsConstructor
public class DataInitializer {
  private final UserRepository users; private final SellerRepository sellers; private final ProductRepository products; private final OrderRepository orders; private final PasswordEncoder encoder;

  @Bean CommandLineRunner seed(){ return args -> {
    if(users.count() > 0) return;
    User customer = users.save(User.builder().name("Nyan Phone Zaw").email("customer@test.com").password(encoder.encode("password123")).role(Role.CUSTOMER).phone("+601234567890").gender("male").username("nyanphonezaw").build());
    User sellerUser = users.save(User.builder().name("Bazaar Seller").email("seller@test.com").password(encoder.encode("password123")).role(Role.SELLER).phone("+60123456789").username("bazaarseller").build());
    users.save(User.builder().name("Admin User").email("admin@test.com").password(encoder.encode("password123")).role(Role.ADMIN).username("admin").build());
    Seller seller = sellers.save(Seller.builder().shopName("Bazaar Seller").ownerName("Bazaar Seller").email("seller@test.com").phone("+60123456789").country("Malaysia").state("Kedah").category("Home & Living").status(SellerStatus.APPROVED).verified(true).owner(sellerUser).story("A demo sustainable shop for Bazaar Hijau.").revenue(new BigDecimal("4520.00")).totalOrders(3).totalProducts(3).logo("https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?w=200&q=80").banner("https://images.unsplash.com/photo-1542601906990-b4d3fb778b09?w=800&q=80").build());
    Product p1 = products.save(Product.builder().name("Handwoven Batik Scarf").description("Handcrafted batik scarf made by local artisans using natural dyes.").category("Women's Clothes").price(new BigDecimal("89.00")).image("https://images.unsplash.com/photo-1601924582970-9238bcb495d6?w=400&q=80").status(ProductStatus.PUBLISHED).rating(4.8).sold(142).discount(0).seller(seller).build());
    Product p2 = products.save(Product.builder().name("Organic Bamboo T-Shirt").description("Sustainable bamboo-fiber t-shirt, breathable and eco-friendly.").category("Men's Clothes").price(new BigDecimal("55.00")).image("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400&q=80").status(ProductStatus.PUBLISHED).rating(4.6).sold(89).discount(10).seller(seller).build());
    Product p3 = products.save(Product.builder().name("Beeswax Wrap Set").description("Reusable beeswax food wraps to replace single-use plastic.").category("Home & Living").price(new BigDecimal("38.00")).image("https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80").status(ProductStatus.PUBLISHED).rating(4.7).sold(180).discount(0).seller(seller).build());
    orders.save(CustomerOrder.builder().customer(customer).seller(seller).product(p1).qty(1).total(new BigDecimal("89.00")).status(OrderStatus.DELIVERED).address("Jalan Hijau 12, Kuala Lumpur").paymentMethod("cod").paymentStatus("COD_PENDING").build());
    orders.save(CustomerOrder.builder().customer(customer).seller(seller).product(p2).qty(2).total(new BigDecimal("110.00")).status(OrderStatus.IN_SHIPPING).address("Jalan Hijau 12, Kuala Lumpur").paymentMethod("cod").paymentStatus("COD_PENDING").build());
    orders.save(CustomerOrder.builder().customer(customer).seller(seller).product(p3).qty(1).total(new BigDecimal("38.00")).status(OrderStatus.IN_PROGRESS).address("Jalan Hijau 12, Kuala Lumpur").paymentMethod("cod").paymentStatus("COD_PENDING").build());
  };}
}
