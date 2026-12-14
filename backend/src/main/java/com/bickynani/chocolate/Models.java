package com.bickynani.chocolate;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="shop_users")
class ShopUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,length=100) String fullName;
 @Column(nullable=false,unique=true,length=150) String email;
 @Column(nullable=false) String passwordHash;
 @Column(length=80) String token;
 protected ShopUser(){}
 ShopUser(String n,String e,String p){fullName=n;email=e;passwordHash=p;}
}
@Entity @Table(name="products")
class Product {
 @Id Long id;
 @Column(nullable=false) String name;
 @Column(length=500) String description;
 @Column(nullable=false) Integer price;
 String image;
 protected Product(){}
 Product(long id,String n,String d,int p,String i){this.id=id;name=n;description=d;price=p;image=i;}
}
@Entity @Table(name="bookings")
class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false) ShopUser user;
 @ManyToOne(optional=false) Product product;
 int quantity; LocalDate bookingDate; String phone; int totalPrice;
 protected Booking(){}
 Booking(ShopUser u,Product p,int q,LocalDate d,String phone){user=u;product=p;quantity=q;bookingDate=d;this.phone=phone;totalPrice=p.price*q;}
}
