package com.example.shop.bootstrap;

import com.example.shop.usecases.boundary.BulkAddOrderLinesInputBoundary;
import com.example.shop.usecases.interactor.BulkAddOrderLinesInteractor;
import com.example.shop.usecases.boundary.AddOrderLineInputBoundary;
import com.example.shop.usecases.boundary.CancelOrderInputBoundary;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary;
import com.example.shop.usecases.boundary.CreateOrderInputBoundary;
import com.example.shop.usecases.boundary.DeliverOrderInputBoundary;
import com.example.shop.usecases.boundary.GetOrderInputBoundary;
import com.example.shop.usecases.boundary.ListOrdersInputBoundary;
import com.example.shop.usecases.boundary.ManageProductsInputBoundary;
import com.example.shop.usecases.boundary.ManageStockInputBoundary;
import com.example.shop.usecases.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.usecases.boundary.ShipOrderInputBoundary;
import com.example.shop.usecases.gateway.OrderNumberGenerator;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.OrderSummaryGateway;
import com.example.shop.usecases.gateway.PaymentAttemptGateway;
import com.example.shop.usecases.gateway.PaymentGateway;
import com.example.shop.usecases.gateway.ProductGateway;
import com.example.shop.usecases.gateway.StockGateway;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.interactor.AddOrderLineInteractor;
import com.example.shop.usecases.interactor.CancelOrderInteractor;
import com.example.shop.usecases.interactor.ConfirmOrderInteractor;
import com.example.shop.usecases.interactor.CreateOrderInteractor;
import com.example.shop.usecases.interactor.DeliverOrderInteractor;
import com.example.shop.usecases.interactor.GetOrderInteractor;
import com.example.shop.usecases.interactor.ListOrdersInteractor;
import com.example.shop.usecases.interactor.ManageProductsInteractor;
import com.example.shop.usecases.interactor.ManageStockInteractor;
import com.example.shop.usecases.interactor.RemoveOrderLineInteractor;
import com.example.shop.usecases.interactor.ShipOrderInteractor;
import com.example.shop.usecases.interactor.StockOperations;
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

    @Bean
    StockOperations stockOperations(StockGateway stocks) {
        return new StockOperations(stocks);
    }

    @Bean
    ManageProductsInputBoundary manageProducts(
            ProductGateway products, StockGateway stocks, TransactionRunner transaction) {
        return new ManageProductsInteractor(products, stocks, transaction);
    }

    @Bean
    ManageStockInputBoundary manageStock(
            StockGateway stocks, StockOperations operations, TransactionRunner transaction) {
        return new ManageStockInteractor(stocks, operations, transaction);
    }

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
            OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
        return new AddOrderLineInteractor(orders, products, transaction);
    }

    @Bean
    BulkAddOrderLinesInputBoundary bulkAddOrderLines(
            OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
        return new BulkAddOrderLinesInteractor(orders, products, transaction);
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
            StockOperations stock,
            PaymentGateway payment,
            TransactionRunner transaction) {
        return new ConfirmOrderInteractor(orders, attempts, stock, payment, transaction);
    }

    @Bean
    ShipOrderInputBoundary shipOrder(
            OrderGateway orders, StockOperations stock, TransactionRunner transaction) {
        return new ShipOrderInteractor(orders, stock, transaction);
    }

    @Bean
    DeliverOrderInputBoundary deliverOrder(OrderGateway orders, TransactionRunner transaction) {
        return new DeliverOrderInteractor(orders, transaction);
    }

    @Bean
    CancelOrderInputBoundary cancelOrder(
            OrderGateway orders,
            StockOperations stock,
            PaymentGateway payment,
            TransactionRunner transaction) {
        return new CancelOrderInteractor(orders, stock, payment, transaction);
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
