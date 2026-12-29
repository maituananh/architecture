package com.example.shop.fake;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.application.DefaultInventoryApplicationService;
import com.example.shop.inventory.application.DefaultProductApplicationService;
import com.example.shop.inventory.application.InventoryApplicationService.ReceiveStockCommand;
import com.example.shop.inventory.application.InventoryApplicationService;
import com.example.shop.inventory.application.InventoryService;
import com.example.shop.inventory.application.ProductApplicationService.CreateProductCommand;
import com.example.shop.inventory.application.ProductApplicationService;
import com.example.shop.inventory.application.view.StockView;
import com.example.shop.ordering.application.DefaultOrderApplicationService;
import com.example.shop.ordering.application.OrderApplicationService.AddOrderLineCommand;
import com.example.shop.ordering.application.OrderApplicationService.CancelOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.ConfirmOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.ConfirmOrderResult;
import com.example.shop.ordering.application.OrderApplicationService.CreateOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService.GetOrderQuery;
import com.example.shop.ordering.application.OrderApplicationService.ShipOrderCommand;
import com.example.shop.ordering.application.OrderApplicationService;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domainservice.OrderNumberGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Use case thật, lắp với interface của vòng trong giả chạy trong bộ nhớ.
 *
 * <p>Không Spring, không database, không Docker. Đây là chỗ thấy rõ nhất lợi ích của việc lõi chỉ phụ
 * thuộc vào interface của chính nó. Lợi ích này đến từ kiến trúc, không phải từ DDD.
 */
public class InMemoryShop {

    private static final Address ADDRESS =
            new Address("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");

    // ----- Đồ giả đứng thay database và cổng thanh toán -----

    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    private final InMemoryProductRepository products = new InMemoryProductRepository();
    private final InMemoryStockItemRepository stockItems = new InMemoryStockItemRepository();
    private final InMemoryPaymentAttemptRepository attempts = new InMemoryPaymentAttemptRepository();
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
    private final ProductApplicationService productService =
            new DefaultProductApplicationService(products, stockItems, transaction);
    private final InventoryApplicationService stockService =
            new DefaultInventoryApplicationService(stockItems, transaction);
    // Không test danh sách đơn ở đây nên đường đọc để null.
    private final OrderApplicationService orderService =
            new DefaultOrderApplicationService(
                    orders, orderNumbers, attempts, null, inventory, payment, transaction, clock);

    public void productInStock(String sku, long price, int quantity) {
        productService.create(new CreateProductCommand(sku, "Sản phẩm " + sku, price));
        stockService.receive(
                new ReceiveStockCommand(List.of(new ReceiveStockCommand.Item(sku, quantity))));
    }

    public String draftOrderWith(String sku, int quantity) {
        String orderNumber =
                orderService.createOrder(new CreateOrderCommand("an@example.com", ADDRESS))
                        .orderNumber();
        addLine(orderNumber, sku, quantity);
        return orderNumber;
    }

    public void addLine(String orderNumber, String sku, int quantity) {
        orderService.addLine(new AddOrderLineCommand(orderNumber, sku, quantity));
    }

    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        return orderService.confirm(
                new ConfirmOrderCommand(orderNumber, idempotencyKey, "tok_ok"));
    }

    public void ship(String orderNumber) {
        orderService.ship(new ShipOrderCommand(orderNumber));
    }

    public void cancel(String orderNumber) {
        orderService.cancel(new CancelOrderCommand(orderNumber));
    }

    public OrderView order(String orderNumber) {
        return orderService.getOrder(new GetOrderQuery(orderNumber));
    }

    public StockView stockOf(String sku) {
        return stockService.getStock(sku);
    }
}
