package com.bazaarhijau.backend.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
  @Value("${app.jwt.secret}") private String secret;
  @Value("${app.jwt.expiration-ms}") private long expirationMs;

  public String extractUsername(String token) { return claims(token).getSubject(); }
  public boolean isValid(String token, UserDetails user) { return extractUsername(token).equals(user.getUsername()) && !claims(token).getExpiration().before(new Date()); }
  public String generateToken(UserDetails user) {
    return Jwts.builder().subject(user.getUsername()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expirationMs)).signWith(key()).compact();
  }
  private Claims claims(String token){ return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload(); }
  private SecretKey key(){
    String s = secret;
    if (s.length() < 48) s = java.util.Base64.getEncoder().encodeToString((s + "-padding-padding-padding-padding").getBytes());
    try { return Keys.hmacShaKeyFor(Decoders.BASE64.decode(s)); } catch(Exception e){ return Keys.hmacShaKeyFor(s.getBytes()); }
  }
}
