package com.example.shop.usecases.fake;

import com.example.shop.usecases.boundary.AddOrderLineInputBoundary;
import com.example.shop.usecases.boundary.AddOrderLineInputBoundary.AddOrderLineInput;
import com.example.shop.usecases.boundary.CancelOrderInputBoundary;
import com.example.shop.usecases.boundary.CancelOrderInputBoundary.CancelOrderInput;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary.ConfirmOrderInput;
import com.example.shop.usecases.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.usecases.fake.ConfirmOrderResult.Confirmed;
import com.example.shop.usecases.fake.ConfirmOrderResult.PaymentDeclined;
import com.example.shop.usecases.boundary.CreateOrderInputBoundary;
import com.example.shop.usecases.boundary.CreateOrderInputBoundary.CreateOrderInput;
import com.example.shop.usecases.boundary.DeliverOrderInputBoundary;
import com.example.shop.usecases.boundary.DeliverOrderInputBoundary.DeliverOrderInput;
import com.example.shop.usecases.boundary.GetOrderInputBoundary;
import com.example.shop.usecases.boundary.GetOrderInputBoundary.GetOrderInput;
import com.example.shop.usecases.boundary.ManageProductsInputBoundary;
import com.example.shop.usecases.boundary.ManageProductsInputBoundary.CreateProductInput;
import com.example.shop.usecases.boundary.ManageStockInputBoundary;
import com.example.shop.usecases.boundary.ManageStockInputBoundary.ReceiveStockInput;
import com.example.shop.usecases.boundary.RemoveOrderLineInputBoundary;
import com.example.shop.usecases.boundary.RemoveOrderLineInputBoundary.RemoveOrderLineInput;
import com.example.shop.usecases.boundary.ShipOrderInputBoundary;
import com.example.shop.usecases.boundary.ShipOrderInputBoundary.ShipOrderInput;
import com.example.shop.usecases.gateway.OrderNumberGenerator;
import com.example.shop.usecases.interactor.AddOrderLineInteractor;
import com.example.shop.usecases.interactor.CancelOrderInteractor;
import com.example.shop.usecases.interactor.ConfirmOrderInteractor;
import com.example.shop.usecases.interactor.CreateOrderInteractor;
import com.example.shop.usecases.interactor.DeliverOrderInteractor;
import com.example.shop.usecases.interactor.GetOrderInteractor;
import com.example.shop.usecases.interactor.ManageProductsInteractor;
import com.example.shop.usecases.interactor.ManageStockInteractor;
import com.example.shop.usecases.interactor.RemoveOrderLineInteractor;
import com.example.shop.usecases.interactor.ShipOrderInteractor;
import com.example.shop.usecases.interactor.StockOperations;
import com.example.shop.usecases.model.OrderOutput;
import com.example.shop.usecases.model.StockOutput;
import com.example.shop.entities.ShippingAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Toàn bộ lõi, lắp với các gateway trong bộ nhớ.
 *
 * <p>Không Spring, không database, không Docker. Đây là lợi ích dễ thấy nhất của việc lõi chỉ phụ
 * thuộc vào gateway: thay gateway thật bằng gateway giả mà use case không hay biết.
 */
public class InMemoryShop {

    public static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");

    private static final ShippingAddress ADDRESS =
            new ShippingAddress("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");

    // Gateway giả
    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    private final InMemoryProductRepository productRepository = new InMemoryProductRepository();
    private final InMemoryStockRepository stockRepository = new InMemoryStockRepository();
    private final InMemoryPaymentAttemptRepository attempts = new InMemoryPaymentAttemptRepository();
    private final InMemoryTransactionRunner transaction =
            new InMemoryTransactionRunner(orders, productRepository, stockRepository, attempts);
    private final AtomicInteger lastOrderNumber = new AtomicInteger();
    private final OrderNumberGenerator orderNumbers =
            () -> "ORD-%08d".formatted(lastOrderNumber.incrementAndGet());
    public final ScriptedPayment payment = new ScriptedPayment();

    // Lõi thật
    private final StockOperations stockOperations = new StockOperations(stockRepository);
    public final ManageProductsInputBoundary products =
            new ManageProductsInteractor(productRepository, stockRepository, transaction);
    public final ManageStockInputBoundary stock =
            new ManageStockInteractor(stockRepository, stockOperations, transaction);
    private final CreateOrderInputBoundary createOrder =
            new CreateOrderInteractor(
                    orders, orderNumbers, transaction, Clock.fixed(NOW, ZoneOffset.UTC));
    private final AddOrderLineInputBoundary addLine =
            new AddOrderLineInteractor(orders, productRepository, transaction);
    private final RemoveOrderLineInputBoundary removeLine =
            new RemoveOrderLineInteractor(orders, transaction);
    private final ConfirmOrderInputBoundary confirmOrder =
            new ConfirmOrderInteractor(orders, attempts, stockOperations, payment, transaction);
    private final ShipOrderInputBoundary shipOrder = new ShipOrderInteractor(orders, stockOperations, transaction);
    private final DeliverOrderInputBoundary deliverOrder = new DeliverOrderInteractor(orders, transaction);
    private final CancelOrderInputBoundary cancelOrder =
            new CancelOrderInteractor(orders, stockOperations, payment, transaction);
    private final GetOrderInputBoundary getOrder = new GetOrderInteractor(orders, transaction);

    // ----- Chuẩn bị dữ liệu -----

    public void product(String sku, long price) {
        products.create(new CreateProductInput(sku, "Sản phẩm " + sku, price));
    }

    public void productInStock(String sku, long price, int quantity) {
        product(sku, price);
        stock.receive(
                new ReceiveStockInput(List.of(new ReceiveStockInput.Item(sku, quantity))));
    }

    public String draftOrder() {
        return createOrder
                .createOrder(new CreateOrderInput("an@example.com", ADDRESS))
                .orderNumber();
    }

    public String draftOrderWith(String sku, int quantity) {
        String orderNumber = draftOrder();
        addLine(orderNumber, sku, quantity);
        return orderNumber;
    }

    public String confirmedOrderWith(String sku, int quantity) {
        String orderNumber = draftOrderWith(sku, quantity);
        confirm(orderNumber, "key-of-" + orderNumber);
        return orderNumber;
    }

    // ----- Gọi use case cho gọn -----

    public OrderOutput addLine(String orderNumber, String sku, int quantity) {
        return addLine.addLine(new AddOrderLineInput(orderNumber, sku, quantity));
    }

    public OrderOutput removeLine(String orderNumber, String sku) {
        return removeLine.removeLine(new RemoveOrderLineInput(orderNumber, sku));
    }

    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        AtomicReference<ConfirmOrderResult> result = new AtomicReference<>();
        confirmOrder.confirm(
                new ConfirmOrderInput(orderNumber, idempotencyKey, "tok_ok"),
                new ConfirmOrderOutputBoundary() {
                    @Override
                    public void confirmed(OrderOutput order) {
                        result.set(new Confirmed(order));
                    }

                    @Override
                    public void paymentDeclined(String number, String reason) {
                        result.set(new PaymentDeclined(number, reason));
                    }
                });
        return result.get();
    }

    public OrderOutput ship(String orderNumber) {
        return shipOrder.ship(new ShipOrderInput(orderNumber));
    }

    public OrderOutput deliver(String orderNumber) {
        return deliverOrder.deliver(new DeliverOrderInput(orderNumber));
    }

    public OrderOutput cancel(String orderNumber) {
        return cancelOrder.cancel(new CancelOrderInput(orderNumber));
    }

    public OrderOutput order(String orderNumber) {
        AtomicReference<OrderOutput> result = new AtomicReference<>();
        getOrder.getOrder(new GetOrderInput(orderNumber), result::set);
        return result.get();
    }

    public StockOutput stockOf(String sku) {
        return stock.getStock(sku);
    }
}
