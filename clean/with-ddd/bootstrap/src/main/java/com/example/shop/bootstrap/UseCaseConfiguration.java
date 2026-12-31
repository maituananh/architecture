package com.example.shop.bootstrap;

import com.example.shop.ordering.application.boundary.BulkAddOrderLinesInputBoundary;
import com.example.shop.ordering.application.interactor.BulkAddOrderLinesInteractor;
import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.application.boundary.ManageProductsInputBoundary;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary;
import com.example.shop.inventory.application.gateway.ProductGateway;
import com.example.shop.inventory.application.gateway.StockItemGateway;
import com.example.shop.inventory.application.interactor.InventoryService;
import com.example.shop.inventory.application.interactor.ManageProductsInteractor;
import com.example.shop.inventory.application.interactor.ManageStockInteractor;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary;
import com.example.shop.ordering.application.boundary.DeliverOrderInputBoundary;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ListOrdersInputBoundary;
import com.example.shop.ordering.application.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.gateway.OrderNumberGenerator;
import com.example.shop.ordering.application.gateway.OrderSummaryGateway;
import com.example.shop.ordering.application.gateway.PaymentAttemptGateway;
import com.example.shop.ordering.application.gateway.PaymentGateway;
import com.example.shop.ordering.application.interactor.AddOrderLineInteractor;
import com.example.shop.ordering.application.interactor.CancelOrderInteractor;
import com.example.shop.ordering.application.interactor.ConfirmOrderInteractor;
import com.example.shop.ordering.application.interactor.CreateOrderInteractor;
import com.example.shop.ordering.application.interactor.DeliverOrderInteractor;
import com.example.shop.ordering.application.interactor.GetOrderInteractor;
import com.example.shop.ordering.application.interactor.ListOrdersInteractor;
import com.example.shop.ordering.application.interactor.RemoveOrderLineInteractor;
import com.example.shop.ordering.application.interactor.ShipOrderInteractor;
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
 * các gateway thì không khai ở đây: Spring tự tìm thấy (component scan) nhờ
 * {@code @Repository} hoặc {@code @Component} trên chúng. Đọc thêm: docs/khai-niem/1-nen-tang.md.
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
    InventoryApi inventory(ProductGateway products, StockItemGateway stockItems) {
        return new InventoryService(products, stockItems);
    }

    @Bean
    ManageProductsInputBoundary manageProducts(
            ProductGateway products,
            StockItemGateway stockItems,
            TransactionRunner transaction) {
        return new ManageProductsInteractor(products, stockItems, transaction);
    }

    @Bean
    ManageStockInputBoundary manageStock(
            StockItemGateway stockItems, TransactionRunner transaction) {
        return new ManageStockInteractor(stockItems, transaction);
    }

    // ----- Context Ordering: chỉ biết InventoryApi, không biết gì khác của Inventory -----

    @Bean
    CreateOrderInputBoundary createOrder(
            OrderGateway orders,
            OrderNumberGenerator orderNumbers,
            TransactionRunner transaction,
            Clock clock) {
        return new CreateOrderInteractor(orders, orderNumbers, transaction, clock);
    }

    @Bean
    AddOrderLineInputBoundary addOrderLine(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        return new AddOrderLineInteractor(orders, inventory, transaction);
    }

    @Bean
    BulkAddOrderLinesInputBoundary bulkAddOrderLines(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        return new BulkAddOrderLinesInteractor(orders, inventory, transaction);
    }

    @Bean
    RemoveOrderLineInputBoundary removeOrderLine(
            OrderGateway orders, TransactionRunner transaction) {
        return new RemoveOrderLineInteractor(orders, transaction);
    }

    @Bean
    ConfirmOrderInputBoundary confirmOrder(
            OrderGateway orders,
            PaymentAttemptGateway attempts,
            InventoryApi inventory,
            PaymentGateway payment,
            TransactionRunner transaction) {
        return new ConfirmOrderInteractor(orders, attempts, inventory, payment, transaction);
    }

    @Bean
    ShipOrderInputBoundary shipOrder(
            OrderGateway orders, InventoryApi inventory, TransactionRunner transaction) {
        return new ShipOrderInteractor(orders, inventory, transaction);
    }

    @Bean
    DeliverOrderInputBoundary deliverOrder(OrderGateway orders, TransactionRunner transaction) {
        return new DeliverOrderInteractor(orders, transaction);
    }

    @Bean
    CancelOrderInputBoundary cancelOrder(
            OrderGateway orders,
            InventoryApi inventory,
            PaymentGateway payment,
            TransactionRunner transaction) {
        return new CancelOrderInteractor(orders, inventory, payment, transaction);
    }

    @Bean
    GetOrderInputBoundary getOrder(OrderGateway orders, TransactionRunner transaction) {
        return new GetOrderInteractor(orders, transaction);
    }

    @Bean
    ListOrdersInputBoundary listOrders(OrderSummaryGateway summaries) {
        return new ListOrdersInteractor(summaries);
    }
}
