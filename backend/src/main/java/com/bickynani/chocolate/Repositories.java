package com.bickynani.chocolate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
interface UserRepository extends JpaRepository<ShopUser,Long>{Optional<ShopUser> findByEmail(String email);Optional<ShopUser> findByToken(String token);}
interface ProductRepository extends JpaRepository<Product,Long>{}
interface BookingRepository extends JpaRepository<Booking,Long>{}
