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

/**
 * COMPOSITION ROOT: nơi duy nhất biết application service nào được lắp từ những gì.
 *
 * <ul>
 *   <li>Dependency Inversion: lõi khai interface nó cần, lớp ngoài viết bản hiện thực.
 *   <li>Dependency Injection: mỗi class nhận thứ nó cần qua constructor, không tự {@code new}.
 *   <li>Inversion of Control: không ai gọi các method {@code @Bean} dưới đây; Spring gọi và tự truyền tham
 *       số vào.
 * </ul>
 *
 * <p>Các class của lõi không có {@code @Service}, vì thế chúng được tạo tay ở đây. Còn bản hiện thực của
 * repository và các interface khác của vòng trong thì không khai ở đây: Spring tự tìm thấy (component scan) nhờ
 * {@code @Repository} hoặc {@code @Component} trên chúng. Đọc thêm: docs/khai-niem/1-nen-tang.md.
 */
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
