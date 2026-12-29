package com.example.shop.bootstrap;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.application.DefaultInventoryApplicationService;
import com.example.shop.inventory.application.DefaultProductApplicationService;
import com.example.shop.inventory.application.InventoryApplicationService;
import com.example.shop.inventory.application.InventoryService;
import com.example.shop.inventory.application.ProductApplicationService;
import com.example.shop.inventory.domainservice.ProductRepository;
import com.example.shop.inventory.domainservice.StockItemRepository;
import com.example.shop.ordering.application.DefaultOrderApplicationService;
import com.example.shop.ordering.application.OrderApplicationService;
import com.example.shop.ordering.application.OrderSummaryQuery;
import com.example.shop.ordering.application.PaymentAttemptRepository;
import com.example.shop.ordering.application.PaymentService;
import com.example.shop.ordering.domainservice.OrderNumberGenerator;
import com.example.shop.ordering.domainservice.OrderRepository;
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

    // ----- Context Inventory -----

    @Bean
    InventoryApi inventory(ProductRepository products, StockItemRepository stockItems) {
        return new InventoryService(products, stockItems);
    }

    @Bean
    ProductApplicationService productService(
            ProductRepository products,
            StockItemRepository stockItems,
            TransactionRunner transaction) {
        return new DefaultProductApplicationService(products, stockItems, transaction);
    }

    @Bean
    InventoryApplicationService inventoryService(
            StockItemRepository stockItems, TransactionRunner transaction) {
        return new DefaultInventoryApplicationService(stockItems, transaction);
    }

    // ----- Context Ordering: chỉ biết InventoryApi, không biết gì khác của Inventory -----

    @Bean
    OrderApplicationService orderService(
            OrderRepository orders,
            OrderNumberGenerator orderNumbers,
            PaymentAttemptRepository attempts,
            OrderSummaryQuery summaries,
            InventoryApi inventory,
            PaymentService payment,
            TransactionRunner transaction,
            Clock clock) {
        return new DefaultOrderApplicationService(
                orders,
                orderNumbers,
                attempts,
                summaries,
                inventory,
                payment,
                transaction,
                clock);
    }
}
