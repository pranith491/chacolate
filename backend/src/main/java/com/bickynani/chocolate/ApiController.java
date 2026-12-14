package com.bickynani.chocolate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins={"http://localhost:8080","http://localhost:5500","http://127.0.0.1:5500"})
class ApiController {
 private final UserRepository users; private final ProductRepository products; private final BookingRepository bookings;
 private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
 ApiController(UserRepository u,ProductRepository p,BookingRepository b){users=u;products=p;bookings=b;}
 record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@Size(min=8) String password){}
 record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 record AuthResponse(String token,String fullName,String email,String message){}
 record BookingRequest(@NotNull Long productId,@Min(1) @Max(20) int quantity,@NotNull LocalDate bookingDate,@NotBlank String phone){}
 record BookingResponse(Long id,String product,int quantity,LocalDate bookingDate,int totalPrice,String message){}
 @PostMapping("/auth/register") ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r){
  String email=r.email().trim().toLowerCase(Locale.ROOT);
  if(users.findByEmail(email).isPresent())return error(HttpStatus.CONFLICT,"An account with this email already exists. Please login.");
  ShopUser u=new ShopUser(r.fullName().trim(),email,encoder.encode(r.password()));users.save(u);
  return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Account created successfully. Please login."));
 }
 @PostMapping("/auth/login") ResponseEntity<?> login(@Valid @RequestBody LoginRequest r){
  ShopUser u=users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT)).orElse(null);
  if(u==null||!encoder.matches(r.password(),u.passwordHash))return error(HttpStatus.UNAUTHORIZED,"Invalid email or password.");
  u.token=UUID.randomUUID().toString();users.save(u);
  return ResponseEntity.ok(new AuthResponse(u.token,u.fullName,u.email,"Login successful."));
 }
 @PostMapping("/auth/logout") ResponseEntity<?> logout(@RequestHeader(value="Authorization",required=false) String h){
  ShopUser u=findUser(h);if(u!=null){u.token=null;users.save(u);}return ResponseEntity.ok(Map.of("message","Logged out."));
 }
 @GetMapping("/products") List<Product> getProducts(){return products.findAll();}
 @PostMapping("/bookings") ResponseEntity<?> book(@RequestHeader(value="Authorization",required=false) String h,@Valid @RequestBody BookingRequest r){
  ShopUser u=findUser(h);if(u==null)return error(HttpStatus.UNAUTHORIZED,"Please login before booking.");
  Product p=products.findById(r.productId()).orElse(null);if(p==null)return error(HttpStatus.NOT_FOUND,"Chocolate product not found.");
  if(r.bookingDate().isBefore(LocalDate.now()))return error(HttpStatus.BAD_REQUEST,"Booking date cannot be in the past.");
  Booking b=bookings.save(new Booking(u,p,r.quantity(),r.bookingDate(),r.phone().trim()));
  return ResponseEntity.status(HttpStatus.CREATED).body(new BookingResponse(b.id,p.name,b.quantity,b.bookingDate,b.totalPrice,"Booking confirmed."));
 }
 private ShopUser findUser(String header){if(header==null||!header.startsWith("Bearer "))return null;return users.findByToken(header.substring(7)).orElse(null);}
 private ResponseEntity<Map<String,String>> error(HttpStatus s,String m){return ResponseEntity.status(s).body(Map.of("message",m));}
}
