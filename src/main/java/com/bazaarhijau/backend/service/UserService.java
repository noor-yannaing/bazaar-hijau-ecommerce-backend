package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.dto.response.ApiResponse;
import com.bazaarhijau.backend.entity.User;
import com.bazaarhijau.backend.enums.Role;
import com.bazaarhijau.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @RequiredArgsConstructor
public class UserService {
  private final UserRepository users;
  public Map<String,Object> profile(User u){
    String[] parts = u.getName().split(" ", 2);
    Map<String,Object> m = new LinkedHashMap<>(); m.put("id", u.getId()); m.put("firstName", parts.length>0?parts[0]:u.getName()); m.put("lastName", parts.length>1?parts[1]:""); m.put("email", u.getEmail()); m.put("phone", u.getPhone()); m.put("gender", u.getGender()); m.put("username", u.getUsername()); return m;
  }
  @Transactional public ApiResponse update(User u, Map<String,Object> data){
    String first = str(data.get("firstName")); String last = str(data.get("lastName")); if(!first.isBlank() || !last.isBlank()) u.setName((first + " " + last).trim());
    if(data.containsKey("phone")) u.setPhone(str(data.get("phone"))); if(data.containsKey("gender")) u.setGender(str(data.get("gender"))); if(data.containsKey("username")) u.setUsername(str(data.get("username"))); users.save(u); return new ApiResponse(true, "Profile updated");
  }
  public List<Map<String,Object>> adminAll(){ return users.findAll().stream().map(u -> { Map<String,Object> m = new LinkedHashMap<>(); m.put("id", u.getId()); m.put("name", u.getName()); m.put("email", u.getEmail()); m.put("role", u.getRole().name().toLowerCase()); m.put("status", u.getStatus()); m.put("joinDate", u.getCreatedAt().toLocalDate().toString()); return m; }).toList(); }
  @Transactional public ApiResponse status(Long id, String status){ User u = users.findById(id).orElseThrow(); u.setStatus(status); return new ApiResponse(true, "User status updated"); }
  private String str(Object o){ return o==null?"":String.valueOf(o); }
}
