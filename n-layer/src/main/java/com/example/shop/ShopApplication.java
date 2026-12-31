package com.example.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext application =
                SpringApplication.run(ShopApplication.class, args);
        // Chạy một lệnh rồi thoát, mã thoát do kênh dòng lệnh đặt.
        if (application.getEnvironment().matchesProfiles("cli")) {
            System.exit(SpringApplication.exit(application));
        }
    }
}
