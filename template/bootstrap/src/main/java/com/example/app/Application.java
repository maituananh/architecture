package com.example.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi động. Đặt ở package gốc để Spring quét được các adapter. Lõi không có annotation nào của
 * Spring, nên bean của lõi được tạo tay trong UseCaseConfiguration.
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
