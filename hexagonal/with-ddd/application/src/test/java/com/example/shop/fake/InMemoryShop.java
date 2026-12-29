package com.example.shop.fake;

import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase.CreateProductCommand;
import com.example.shop.inventory.application.port.in.ManageProductsUseCase;
import com.example.shop.inventory.application.port.in.ManageStockUseCase.ReceiveStockCommand;
import com.example.shop.inventory.application.port.in.ManageStockUseCase;
import com.example.shop.inventory.application.service.InventoryService;
import com.example.shop.inventory.application.service.ManageProductsService;
import com.example.shop.inventory.application.service.ManageStockService;
import com.example.shop.inventory.application.view.StockView;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase.AddOrderLineCommand;
import com.example.shop.ordering.application.port.in.AddOrderLineUseCase;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase.CancelOrderCommand;
import com.example.shop.ordering.application.port.in.CancelOrderUseCase;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderCommand;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase.CreateOrderCommand;
import com.example.shop.ordering.application.port.in.CreateOrderUseCase;
import com.example.shop.ordering.application.port.in.GetOrderUseCase.GetOrderQuery;
import com.example.shop.ordering.application.port.in.GetOrderUseCase;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase.ShipOrderCommand;
import com.example.shop.ordering.application.port.in.ShipOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNumberGenerator;
import com.example.shop.ordering.application.service.AddOrderLineService;
import com.example.shop.ordering.application.service.CancelOrderService;
import com.example.shop.ordering.application.service.ConfirmOrderService;
import com.example.shop.ordering.application.service.CreateOrderService;
import com.example.shop.ordering.application.service.GetOrderService;
import com.example.shop.ordering.application.service.ShipOrderService;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Address;
import com.example.shop.ordering.domain.DiscountService;
import com.example.shop.ordering.domain.OrderNumber;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Use case thật, lắp với port giả chạy trong bộ nhớ.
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

    /** Ghi lại những thông báo lõi phát ra ngoài. */
    public final List<OrderConfirmedNotice> notices = new ArrayList<>();

    private final DiscountService discounts = DiscountService.standard();
    private final InventoryApi inventory = new InventoryService(products, stockItems);
    private final ManageProductsUseCase manageProducts =
            new ManageProductsService(products, stockItems, transaction);
    private final ManageStockUseCase manageStock = new ManageStockService(stockItems, transaction);
    private final CreateOrderUseCase createOrder =
            new CreateOrderService(orders, orderNumbers, discounts, transaction, clock);
    private final AddOrderLineUseCase addLine =
            new AddOrderLineService(orders, inventory, discounts, transaction);
    private final ConfirmOrderUseCase confirmOrder =
            new ConfirmOrderService(
                    orders, attempts, inventory, payment, notices::add, transaction);
    private final ShipOrderUseCase shipOrder =
            new ShipOrderService(orders, inventory, transaction);
    private final CancelOrderUseCase cancelOrder =
            new CancelOrderService(orders, inventory, payment, transaction);
    private final GetOrderUseCase getOrder = new GetOrderService(orders, transaction);

    public void productInStock(String sku, long price, int quantity) {
        manageProducts.create(new CreateProductCommand(sku, "Sản phẩm " + sku, price));
        manageStock.receive(
                new ReceiveStockCommand(List.of(new ReceiveStockCommand.Item(sku, quantity))));
    }

    public String draftOrderWith(String sku, int quantity) {
        String orderNumber =
                createOrder.createOrder(new CreateOrderCommand("an@example.com", ADDRESS, null))
                        .orderNumber();
        addLine(orderNumber, sku, quantity);
        return orderNumber;
    }

    public void addLine(String orderNumber, String sku, int quantity) {
        addLine.addLine(new AddOrderLineCommand(orderNumber, sku, quantity));
    }

    public ConfirmOrderResult confirm(String orderNumber, String idempotencyKey) {
        return confirmOrder.confirm(
                new ConfirmOrderCommand(orderNumber, idempotencyKey, "tok_ok"));
    }

    public void ship(String orderNumber) {
        shipOrder.ship(new ShipOrderCommand(orderNumber));
    }

    public void cancel(String orderNumber) {
        cancelOrder.cancel(new CancelOrderCommand(orderNumber));
    }

    public OrderView order(String orderNumber) {
        return getOrder.getOrder(new GetOrderQuery(orderNumber));
    }

    public StockView stockOf(String sku) {
        return manageStock.getStock(sku);
    }
}
