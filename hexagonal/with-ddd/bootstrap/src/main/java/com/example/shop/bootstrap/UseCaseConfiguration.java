package com.example.shop.bootstrap;

import com.example.shop.inventory.application.service.InventoryService;
import com.example.shop.loyalty.application.port.in.GetLoyaltyPointsUseCase;
import com.example.shop.loyalty.application.port.in.UpdateLoyaltyPointsUseCase;
import com.example.shop.loyalty.application.port.out.LoyaltyAccountRepository;
import com.example.shop.loyalty.application.service.GetLoyaltyPointsService;
import com.example.shop.loyalty.application.service.UpdateLoyaltyPointsService;
import com.example.shop.inventory.application.port.out.StockItemRepository;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.notification.application.port.in.SendOrderConfirmationUseCase;
import com.example.shop.notification.application.port.out.EmailSender;
import com.example.shop.notification.application.service.SendOrderConfirmationService;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import com.example.shop.reporting.application.port.in.GetSalesReportUseCase;
import com.example.shop.reporting.application.port.out.SalesReportQuery;
import com.example.shop.reporting.application.service.GetSalesReportService;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase;
import com.example.shop.ordering.application.port.in.DeliverOrderUseCase;
import com.example.shop.ordering.application.port.in.GetOrderUseCase;
import com.example.shop.ordering.application.port.in.ListOrdersUseCase;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase;
import com.example.shop.inventory.application.port.in.ManageStockUseCase;
import com.example.shop.ordering.application.port.in.RemoveOrderLineUseCase;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.port.out.OrderSummaryQuery;
import com.example.shop.ordering.application.port.out.PaymentAttemptRepository;
import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.inventory.application.port.out.ProductRepository;
import com.example.shop.application.TransactionRunner;
import com.example.shop.ordering.application.service.AddOrderLineService;
import com.example.shop.ordering.application.service.CancelOrderService;
import com.example.shop.ordering.application.service.ConfirmOrderService;
import com.example.shop.ordering.application.service.CreateOrderService;
import com.example.shop.ordering.application.service.DeliverOrderService;
import com.example.shop.ordering.application.service.GetOrderService;
import com.example.shop.ordering.application.service.ListOrdersService;
import com.example.shop.inventory.application.service.ManageProductsService;
import com.example.shop.inventory.application.service.ManageStockService;
import com.example.shop.ordering.application.service.RemoveOrderLineService;
import com.example.shop.ordering.application.service.ShipOrderService;
import com.example.shop.ordering.domain.DiscountService;
import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * COMPOSITION ROOT: nơi duy nhất biết use case nào được lắp từ những gì.
 *
 * <ul>
 *   <li>Dependency Inversion: lõi khai interface nó cần, lớp ngoài viết bản hiện thực.
 *   <li>Dependency Injection: mỗi class nhận thứ nó cần qua constructor, không tự {@code new}.
 *   <li>Inversion of Control: không ai gọi các method {@code @Bean} dưới đây; Spring gọi và tự truyền tham
 *       số vào.
 * </ul>
 *
 * <p>Các class của lõi không có {@code @Service}, vì thế chúng được tạo tay ở đây. Còn bản hiện thực của
 * các port ra thì không khai ở đây: Spring tự tìm thấy (component scan) nhờ
 * {@code @Repository} hoặc {@code @Component} trên chúng. Đọc thêm: docs/khai-niem/1-nen-tang.md.
 *
 * <p>Bản không DDD lắp theo đúng cách này.
 */
@Configuration
class UseCaseConfiguration {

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
    ManageProductsUseCase manageProducts(
            ProductRepository products,
            StockItemRepository stockItems,
            TransactionRunner transaction) {
        return new ManageProductsService(products, stockItems, transaction);
    }

    @Bean
    ManageStockUseCase manageStock(
            StockItemRepository stockItems, TransactionRunner transaction) {
        return new ManageStockService(stockItems, transaction);
    }

    // ----- Context Loyalty: chỉ nghe thông báo của Ordering -----

    @Bean
    UpdateLoyaltyPointsUseCase updateLoyaltyPoints(
            LoyaltyAccountRepository accounts, TransactionRunner transaction) {
        return new UpdateLoyaltyPointsService(accounts, transaction);
    }

    @Bean
    GetLoyaltyPointsUseCase getLoyaltyPoints(
            LoyaltyAccountRepository accounts, TransactionRunner transaction) {
        return new GetLoyaltyPointsService(accounts, transaction);
    }

    // ----- Context Notification -----

    @Bean
    SendOrderConfirmationUseCase sendOrderConfirmation(EmailSender emails) {
        return new SendOrderConfirmationService(emails);
    }

    // ----- Báo cáo: đường đọc riêng -----

    @Bean
    GetSalesReportUseCase getSalesReport(SalesReportQuery report) {
        return new GetSalesReportService(report);
    }

    // ----- Context Ordering: chỉ biết InventoryApi, không biết gì khác của Inventory -----

    /** Domain Service cũng là class thuần Java, nên cũng được tạo tay ở đây. */
    @Bean
    DiscountService discountService() {
        return DiscountService.standard();
    }

    @Bean
    CreateOrderUseCase createOrder(
            OrderRepository orders,
            OrderNumberGenerator orderNumbers,
            DiscountService discounts,
            TransactionRunner transaction,
            Clock clock) {
        return new CreateOrderService(orders, orderNumbers, discounts, transaction, clock);
    }

    @Bean
    AddOrderLineUseCase addOrderLine(
            OrderRepository orders,
            InventoryApi inventory,
            DiscountService discounts,
            TransactionRunner transaction) {
        return new AddOrderLineService(orders, inventory, discounts, transaction);
    }

    @Bean
    RemoveOrderLineUseCase removeOrderLine(
            OrderRepository orders, DiscountService discounts, TransactionRunner transaction) {
        return new RemoveOrderLineService(orders, discounts, transaction);
    }

    @Bean
    ConfirmOrderUseCase confirmOrder(
            OrderRepository orders,
            PaymentAttemptRepository attempts,
            InventoryApi inventory,
            PaymentPort payment,
            OrderNoticePublisher notices,
            TransactionRunner transaction) {
        return new ConfirmOrderService(
                orders, attempts, inventory, payment, notices, transaction);
    }

    @Bean
    ShipOrderUseCase shipOrder(
            OrderRepository orders, InventoryApi inventory, TransactionRunner transaction) {
        return new ShipOrderService(orders, inventory, transaction);
    }

    @Bean
    DeliverOrderUseCase deliverOrder(OrderRepository orders, TransactionRunner transaction) {
        return new DeliverOrderService(orders, transaction);
    }

    @Bean
    CancelOrderUseCase cancelOrder(
            OrderRepository orders,
            InventoryApi inventory,
            PaymentPort payment,
            OrderNoticePublisher notices,
            TransactionRunner transaction) {
        return new CancelOrderService(orders, inventory, payment, notices, transaction);
    }

    @Bean
    GetOrderUseCase getOrder(OrderRepository orders, TransactionRunner transaction) {
        return new GetOrderService(orders, transaction);
    }

    @Bean
    ListOrdersUseCase listOrders(OrderSummaryQuery summaries) {
        return new ListOrdersService(summaries);
    }
}
