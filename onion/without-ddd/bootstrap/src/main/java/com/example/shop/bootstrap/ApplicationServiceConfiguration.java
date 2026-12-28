package com.example.shop.bootstrap;

import com.example.shop.application.DefaultInventoryApplicationService;
import com.example.shop.application.DefaultOrderApplicationService;
import com.example.shop.application.DefaultProductApplicationService;
import com.example.shop.application.InventoryApplicationService;
import com.example.shop.application.OrderApplicationService;
import com.example.shop.application.OrderSummaryQuery;
import com.example.shop.application.PaymentService;
import com.example.shop.application.ProductApplicationService;
import com.example.shop.application.StockOperations;
import com.example.shop.application.TransactionRunner;
import com.example.shop.domain.service.OrderNumberGenerator;
import com.example.shop.domain.service.OrderRepository;
import com.example.shop.domain.service.PaymentAttemptRepository;
import com.example.shop.domain.service.ProductRepository;
import com.example.shop.domain.service.StockRepository;
import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root: nơi duy nhất biết application service nào được lắp từ những gì. */
@Configuration
class ApplicationServiceConfiguration {

    /** Cắt tới micro giây, đúng độ chính xác của PostgreSQL. Lõi không cần biết điều đó. */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    }

    @Bean
    StockOperations stockOperations(StockRepository stocks) {
        return new StockOperations(stocks);
    }

    @Bean
    ProductApplicationService productService(
            ProductRepository products, StockRepository stocks, TransactionRunner transaction) {
        return new DefaultProductApplicationService(products, stocks, transaction);
    }

    @Bean
    InventoryApplicationService inventoryService(
            StockRepository stocks, StockOperations operations, TransactionRunner transaction) {
        return new DefaultInventoryApplicationService(stocks, operations, transaction);
    }

    @Bean
    OrderApplicationService orderService(
            OrderRepository orders,
            ProductRepository products,
            PaymentAttemptRepository attempts,
            OrderNumberGenerator orderNumbers,
            OrderSummaryQuery summaries,
            StockOperations stock,
            PaymentService payment,
            TransactionRunner transaction,
            Clock clock) {
        return new DefaultOrderApplicationService(
                orders,
                products,
                attempts,
                orderNumbers,
                summaries,
                stock,
                payment,
                transaction,
                clock);
    }
}
