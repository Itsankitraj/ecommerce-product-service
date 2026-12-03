package com.example.ecommerceproductservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableCaching
public class EcommerceProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceProductServiceApplication.class, args);
    }
}
