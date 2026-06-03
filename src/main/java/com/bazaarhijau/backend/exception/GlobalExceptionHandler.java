package com.bazaarhijau.backend.exception;

import com.bazaarhijau.backend.dto.response.ApiResponse;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ApiResponse> bad(BadRequestException ex){ return ResponseEntity.badRequest().body(new ApiResponse(false, ex.getMessage())); }
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponse> notFound(ResourceNotFoundException ex){ return ResponseEntity.status(404).body(new ApiResponse(false, ex.getMessage())); }
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiResponse> denied(AccessDeniedException ex){ return ResponseEntity.status(403).body(new ApiResponse(false, "Access denied")); }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse> invalid(MethodArgumentNotValidException ex){
    String msg = ex.getBindingResult().getFieldErrors().stream().findFirst().map(e -> e.getField() + " " + e.getDefaultMessage()).orElse("Validation failed");
    return ResponseEntity.badRequest().body(new ApiResponse(false, msg));
  }
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse> generic(Exception ex){ return ResponseEntity.status(500).body(new ApiResponse(false, ex.getMessage())); }
}
