package com.bickynani.chocolate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
class DataInitializer {
 @Bean CommandLineRunner seed(ProductRepository repo){return args->{
  if(repo.count()==0){
   repo.save(new Product(1,"Dairy Milk Signature","Creamy milk chocolate with a smooth, rich finish.",2000,"assets/dairy-milk.jpg"));
   repo.save(new Product(2,"Golden Hazelnut Pralines","Crunchy roasted hazelnut centres wrapped in chocolate.",2500,"assets/ferrero-rocher.jpg"));
   repo.save(new Product(3,"Caramel Crunch Chocolate","A delicious blend of caramel, peanuts and chocolate.",3500,"assets/snickers.jpg"));
   repo.save(new Product(4,"KitKat Premium Box","Crisp wafer layers covered in silky chocolate.",3000,"assets/kitkat.jpg"));
  }
 };}
}
