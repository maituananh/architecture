package com.example.shop.application.fake;

import com.example.shop.application.DefaultInventoryApplicationService;
import com.example.shop.application.DefaultOrderApplicationService;
import com.example.shop.application.DefaultProductApplicationService;
import com.example.shop.application.StockOperations;
import com.example.shop.application.OrderApplicationService;
import com.example.shop.application.OrderApplicationService.AddOrderLineCommand;
import com.example.shop.application.OrderApplicationService.CancelOrderCommand;
import com.example.shop.application.OrderApplicationService.ConfirmOrderCommand;
import com.example.shop.application.OrderApplicationService.ConfirmOrderResult;
import com.example.shop.application.OrderApplicationService.CreateOrderCommand;
import com.example.shop.application.OrderApplicationService.DeliverOrderCommand;
import com.example.shop.application.OrderApplicationService.GetOrderQuery;
import com.example.shop.application.ProductApplicationService;
import com.example.shop.application.ProductApplicationService.CreateProductCommand;
import com.example.shop.application.InventoryApplicationService;
import com.example.shop.application.InventoryApplicationService.ReceiveStockCommand;
import com.example.shop.application.OrderApplicationService.RemoveOrderLineCommand;
import com.example.shop.application.OrderApplicationService.ShipOrderCommand;
import com.example.shop.domain.service.OrderNumberGenerator;
import com.example.shop.application.view.OrderView;
import com.example.shop.application.view.StockView;
import com.example.shop.domain.model.ShippingAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Toàn bộ lõi, lắp với các bản giả trong bộ nhớ.
 *
 * <p>Không Spring, không database, không Docker. Đây là lợi ích dễ thấy nhất của việc lõi chỉ phụ
 * thuộc vào interface: thay bản thật bằng bản giả mà lõi không hay biết.
 */
public class InMemoryShop {

    public static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");

    private static final ShippingAddress ADDRESS =
            new ShippingAddress("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");

    // Vòng ngoài giả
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
    public final ProductApplicationService products =
            new DefaultProductApplicationService(productRepository, stockRepository, transaction);
    public final InventoryApplicationService stock =
            new DefaultInventoryApplicationService(stockRepository, stockOperations, transaction);
    private final OrderApplicationService orderService =
            new DefaultOrderApplicationService(
                    orders,
                    productRepository,
                    attempts,
                    orderNumbers,
                    // Không unit test nào liệt kê đơn; contract test lo phần đó.
                    (status, page, size) -> {
                        throw new UnsupportedOperationException();
                    },
                    stockOperations,
                    payment,
                    transaction,
                    Clock.fixed(NOW, ZoneOffset.UTC));

    // ----- Chuẩn bị dữ liệu -----

    public void product(String sku, long price) {
        products.create(new CreateProductCommand(sku, "Sản phẩm " + sku, price));
    }

    public void productInStock(String sku, long price, int quantity) {
        product(sku, price);
        stock.receive(
                new ReceiveStockCommand(List.of(new ReceiveStockCommand.Item(sku, quantity))));
    }

    public String draftOrder() {
        return orderService.createOrder(new CreateOrderCommand("an@example.com", ADDRESS))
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

    public OrderView addLine(String orderNumber, String sku, int quantity) {
        return orderService.addLine(new AddOrderLineCommand(orderNumber, sku, quantity));
    }

    public OrderView removeLine(String orderNumber, String sku) {
        return orderService.removeLine(new RemoveOrderLineCommand(orderNumber, sku));
    }

    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        return orderService.confirm(
                new ConfirmOrderCommand(orderNumber, idempotencyKey, "tok_ok"));
    }

    public OrderView ship(String orderNumber) {
        return orderService.ship(new ShipOrderCommand(orderNumber));
    }

    public OrderView deliver(String orderNumber) {
        return orderService.deliver(new DeliverOrderCommand(orderNumber));
    }

    public OrderView cancel(String orderNumber) {
        return orderService.cancel(new CancelOrderCommand(orderNumber));
    }

    public OrderView order(String orderNumber) {
        return orderService.getOrder(new GetOrderQuery(orderNumber));
    }

    public StockView stockOf(String sku) {
        return stock.getStock(sku);
    }
}
