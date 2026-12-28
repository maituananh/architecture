package com.example.shop.application.fake;

import com.example.shop.application.port.in.AddOrderLineUseCase;
import com.example.shop.application.port.in.AddOrderLineUseCase.AddOrderLineCommand;
import com.example.shop.application.port.in.CancelOrderUseCase;
import com.example.shop.application.port.in.CancelOrderUseCase.CancelOrderCommand;
import com.example.shop.application.port.in.ConfirmOrderUseCase;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderCommand;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult;
import com.example.shop.application.port.in.CreateOrderUseCase;
import com.example.shop.application.port.in.CreateOrderUseCase.CreateOrderCommand;
import com.example.shop.application.port.in.DeliverOrderUseCase;
import com.example.shop.application.port.in.DeliverOrderUseCase.DeliverOrderCommand;
import com.example.shop.application.port.in.GetOrderUseCase;
import com.example.shop.application.port.in.GetOrderUseCase.GetOrderQuery;
import com.example.shop.application.port.in.ManageProductsUseCase;
import com.example.shop.application.port.in.ManageProductsUseCase.CreateProductCommand;
import com.example.shop.application.port.in.ManageStockUseCase;
import com.example.shop.application.port.in.ManageStockUseCase.ReceiveStockCommand;
import com.example.shop.application.port.in.RemoveOrderLineUseCase;
import com.example.shop.application.port.in.RemoveOrderLineUseCase.RemoveOrderLineCommand;
import com.example.shop.application.port.in.ShipOrderUseCase;
import com.example.shop.application.port.in.ShipOrderUseCase.ShipOrderCommand;
import com.example.shop.application.port.out.OrderNumberGenerator;
import com.example.shop.application.service.AddOrderLineService;
import com.example.shop.application.service.CancelOrderService;
import com.example.shop.application.service.ConfirmOrderService;
import com.example.shop.application.service.CreateOrderService;
import com.example.shop.application.service.DeliverOrderService;
import com.example.shop.application.service.GetOrderService;
import com.example.shop.application.service.ManageProductsService;
import com.example.shop.application.service.ManageStockService;
import com.example.shop.application.service.RemoveOrderLineService;
import com.example.shop.application.service.ShipOrderService;
import com.example.shop.application.service.StockOperations;
import com.example.shop.application.view.OrderView;
import com.example.shop.application.view.StockView;
import com.example.shop.domain.ShippingAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Toàn bộ lõi, lắp với các adapter trong bộ nhớ.
 *
 * <p>Không Spring, không database, không Docker. Đây là lợi ích dễ thấy nhất của việc lõi chỉ phụ
 * thuộc vào port: thay adapter thật bằng adapter giả mà lõi không hay biết.
 */
public class InMemoryShop {

    public static final Instant NOW = Instant.parse("2026-12-28T10:00:00Z");

    private static final ShippingAddress ADDRESS =
            new ShippingAddress("Nguyễn Văn An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội");

    // Adapter giả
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
    public final ManageProductsUseCase products =
            new ManageProductsService(productRepository, stockRepository, transaction);
    public final ManageStockUseCase stock =
            new ManageStockService(stockRepository, stockOperations, transaction);
    private final CreateOrderUseCase createOrder =
            new CreateOrderService(
                    orders, orderNumbers, transaction, Clock.fixed(NOW, ZoneOffset.UTC));
    private final AddOrderLineUseCase addLine =
            new AddOrderLineService(orders, productRepository, transaction);
    private final RemoveOrderLineUseCase removeLine =
            new RemoveOrderLineService(orders, transaction);
    private final ConfirmOrderUseCase confirmOrder =
            new ConfirmOrderService(orders, attempts, stockOperations, payment, transaction);
    private final ShipOrderUseCase shipOrder = new ShipOrderService(orders, stockOperations, transaction);
    private final DeliverOrderUseCase deliverOrder = new DeliverOrderService(orders, transaction);
    private final CancelOrderUseCase cancelOrder =
            new CancelOrderService(orders, stockOperations, payment, transaction);
    private final GetOrderUseCase getOrder = new GetOrderService(orders, transaction);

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
        return createOrder
                .createOrder(new CreateOrderCommand("an@example.com", ADDRESS))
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
        return addLine.addLine(new AddOrderLineCommand(orderNumber, sku, quantity));
    }

    public OrderView removeLine(String orderNumber, String sku) {
        return removeLine.removeLine(new RemoveOrderLineCommand(orderNumber, sku));
    }

    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        return confirmOrder.confirm(
                new ConfirmOrderCommand(orderNumber, idempotencyKey, "tok_ok"));
    }

    public OrderView ship(String orderNumber) {
        return shipOrder.ship(new ShipOrderCommand(orderNumber));
    }

    public OrderView deliver(String orderNumber) {
        return deliverOrder.deliver(new DeliverOrderCommand(orderNumber));
    }

    public OrderView cancel(String orderNumber) {
        return cancelOrder.cancel(new CancelOrderCommand(orderNumber));
    }

    public OrderView order(String orderNumber) {
        return getOrder.getOrder(new GetOrderQuery(orderNumber));
    }

    public StockView stockOf(String sku) {
        return stock.getStock(sku);
    }
}
