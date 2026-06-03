package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.entity.*;

public class BaseMapper {
  public static String lower(Enum<?> e){ return e == null ? null : e.name().toLowerCase(); }
  public static ProductResponse product(Product p){ return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getRating(), p.getSold(), p.getCategory(), p.getSeller().getShopName(), p.getSeller().getId(), p.getImage(), p.getDescription(), p.getDiscount()); }
  public static SellerResponse seller(Seller s, long orders, long products){ return new SellerResponse(s.getId(), s.getShopName(), s.getOwnerName(), s.getEmail(), s.getCategory(), s.getCountry(), s.getState(), s.getPhone(), lower(s.getStatus()), s.isVerified(), s.getRevenue(), orders, products, s.getStory(), s.getLogo(), s.getBanner(), s.getBankQrCode()); }
}
