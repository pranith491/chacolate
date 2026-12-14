package com.bickynani.chocolate;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.Map;
@RestControllerAdvice
class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 ResponseEntity<?> invalid(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(Map.of("message","Please check the details you entered."));}
 @ExceptionHandler(HttpMessageNotReadableException.class)
 ResponseEntity<?> unreadable(Exception e){return ResponseEntity.badRequest().body(Map.of("message","Invalid request data. Please check the form."));}
 @ExceptionHandler(Exception.class)
 ResponseEntity<?> other(Exception e){return ResponseEntity.status(500).body(Map.of("message","Server error. Please try again."));}
}
