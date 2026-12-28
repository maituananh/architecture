package com.example.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi động. Đặt ở package gốc để Spring quét được các class ở vòng ngoài. Lõi không có annotation nào của
 * Spring, nên bean của lõi được tạo tay trong UseCaseConfiguration.
 */
@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
