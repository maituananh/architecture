package com.example.shop.fake;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.application.boundary.ManageProductsInputBoundary.CreateProductInput;
import com.example.shop.inventory.application.boundary.ManageProductsInputBoundary;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary.ReceiveStockInput;
import com.example.shop.inventory.application.boundary.ManageStockInputBoundary;
import com.example.shop.inventory.application.interactor.InventoryService;
import com.example.shop.inventory.application.interactor.ManageProductsInteractor;
import com.example.shop.inventory.application.interactor.ManageStockInteractor;
import com.example.shop.inventory.application.model.StockOutput;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary.AddOrderLineInput;
import com.example.shop.ordering.application.boundary.AddOrderLineInputBoundary;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary.CancelOrderInput;
import com.example.shop.ordering.application.boundary.CancelOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary.ConfirmOrderInput;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary.CreateOrderInput;
import com.example.shop.ordering.application.boundary.CreateOrderInputBoundary;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary.GetOrderInput;
import com.example.shop.ordering.application.boundary.GetOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary.ShipOrderInput;
import com.example.shop.ordering.application.boundary.ShipOrderInputBoundary;
import com.example.shop.ordering.application.gateway.OrderNumberGenerator;
import com.example.shop.ordering.application.interactor.AddOrderLineInteractor;
import com.example.shop.ordering.application.interactor.CancelOrderInteractor;
import com.example.shop.ordering.application.interactor.ConfirmOrderInteractor;
import com.example.shop.ordering.application.interactor.CreateOrderInteractor;
import com.example.shop.ordering.application.interactor.GetOrderInteractor;
import com.example.shop.ordering.application.interactor.ShipOrderInteractor;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderNumber;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Use case thật, lắp với gateway giả chạy trong bộ nhớ.
 *
 * <p>Không Spring, không database, không Docker. Đây là chỗ thấy rõ nhất lợi ích của việc lõi chỉ phụ
 * thuộc vào interface của chính nó. Lợi ích này đến từ kiến trúc, không phải từ DDD.
 */
public class InMemoryShop {

    private static final Address ADDRESS =
            new Address("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");

    // ----- Đồ giả đứng thay database và cổng thanh toán -----

    private final InMemoryOrderGateway orders = new InMemoryOrderGateway();
    private final InMemoryProductGateway products = new InMemoryProductGateway();
    private final InMemoryStockItemGateway stockItems = new InMemoryStockItemGateway();
    private final InMemoryPaymentAttemptGateway attempts = new InMemoryPaymentAttemptGateway();
    private final InMemoryTransactionRunner transaction =
            new InMemoryTransactionRunner(orders, products, stockItems, attempts);
    private final AtomicInteger lastOrderNumber = new AtomicInteger();
    private final OrderNumberGenerator orderNumbers =
            () -> new OrderNumber("ORD-%08d".formatted(lastOrderNumber.incrementAndGet()));
    private final Clock clock =
            Clock.fixed(Instant.parse("2026-12-28T10:00:00Z"), ZoneOffset.UTC);
    public final ScriptedPayment payment = new ScriptedPayment();

    // ----- Lõi thật -----

    private final InventoryApi inventory = new InventoryService(products, stockItems);
    private final ManageProductsInputBoundary manageProducts =
            new ManageProductsInteractor(products, stockItems, transaction);
    private final ManageStockInputBoundary manageStock =
            new ManageStockInteractor(stockItems, transaction);
    private final CreateOrderInputBoundary createOrder =
            new CreateOrderInteractor(orders, orderNumbers, transaction, clock);
    private final AddOrderLineInputBoundary addLine =
            new AddOrderLineInteractor(orders, inventory, transaction);
    private final ConfirmOrderInputBoundary confirmOrder =
            new ConfirmOrderInteractor(orders, attempts, inventory, payment, transaction);
    private final ShipOrderInputBoundary shipOrder =
            new ShipOrderInteractor(orders, inventory, transaction);
    private final CancelOrderInputBoundary cancelOrder =
            new CancelOrderInteractor(orders, inventory, payment, transaction);
    private final GetOrderInputBoundary getOrder = new GetOrderInteractor(orders, transaction);

    public void productInStock(String sku, long price, int quantity) {
        manageProducts.create(new CreateProductInput(sku, "Sản phẩm " + sku, price));
        manageStock.receive(
                new ReceiveStockInput(List.of(new ReceiveStockInput.Item(sku, quantity))));
    }

    public String draftOrderWith(String sku, int quantity) {
        String orderNumber =
                createOrder.createOrder(new CreateOrderInput("an@example.com", ADDRESS))
                        .orderNumber();
        addLine(orderNumber, sku, quantity);
        return orderNumber;
    }

    public void addLine(String orderNumber, String sku, int quantity) {
        addLine.addLine(new AddOrderLineInput(orderNumber, sku, quantity));
    }

    /** Đóng vai presenter: ghi lại method nào của output boundary đã được gọi. */
    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        AtomicReference<ConfirmOrderResult> result = new AtomicReference<>();
        confirmOrder.confirm(
                new ConfirmOrderInput(orderNumber, idempotencyKey, "tok_ok"),
                new ConfirmOrderOutputBoundary() {
                    @Override
                    public void confirmed(OrderOutput order) {
                        result.set(new ConfirmOrderResult.Confirmed(order));
                    }

                    @Override
                    public void paymentDeclined(String number, String reason) {
                        result.set(new ConfirmOrderResult.PaymentDeclined(number, reason));
                    }
                });
        return result.get();
    }

    public void ship(String orderNumber) {
        shipOrder.ship(new ShipOrderInput(orderNumber));
    }

    public void cancel(String orderNumber) {
        cancelOrder.cancel(new CancelOrderInput(orderNumber));
    }

    public OrderOutput order(String orderNumber) {
        AtomicReference<OrderOutput> result = new AtomicReference<>();
        getOrder.getOrder(new GetOrderInput(orderNumber), result::set);
        return result.get();
    }

    public StockOutput stockOf(String sku) {
        return manageStock.getStock(sku);
    }
}
