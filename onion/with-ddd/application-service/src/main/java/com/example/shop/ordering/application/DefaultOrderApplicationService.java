package com.example.shop.ordering.application;

import com.example.shop.application.TransactionRunner;
import com.example.shop.domainservice.PageResult;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.SellableProduct;
import com.example.shop.inventory.api.StockRequest;
import com.example.shop.ordering.application.view.OrderSummary;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.EmailAddress;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderNotFoundException;
import com.example.shop.ordering.domain.OrderNumber;
import com.example.shop.ordering.domain.ProductSnapshot;
import com.example.shop.ordering.domainservice.OrderNumberGenerator;
import com.example.shop.ordering.domainservice.OrderRepository;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Class mẫu của khái niệm APPLICATION SERVICE (case D12).
 *
 * <ul>
 *   <li>Là gì: người điều phối. Lấy aggregate, bảo nó làm, gọi ra ngoài, lưu lại. Không chứa quy tắc
 *       nghiệp vụ.
 *   <li>Vì sao cần: thứ tự các bước, transaction và việc chống thu tiền hai lần là chuyện của ứng dụng,
 *       không phải của đơn hàng.
 *   <li>Without-ddd: cùng các method này còn tự kiểm tra trạng thái đơn, tự đếm dòng và gọi
 *       {@code setStatus}.
 * </ul>
 *
 * <p>So với hexagonal/with-ddd: chín class {@code *Service} ở đó là chín method ở đây. Thân method gần
 * như giống hệt, vì quy tắc nằm trong {@link Order}, không đổi theo kiến trúc.
 *
 * <p>Sửa đơn và tồn kho (hai aggregate, hai context) trong một transaction. Điều này cố ý lệch lời
 * khuyên "mỗi transaction một aggregate" để giữ bài toán đơn giản; xem case D27.
 */
public class DefaultOrderApplicationService implements OrderApplicationService {

    private final OrderRepository orders;
    private final OrderNumberGenerator orderNumbers;
    private final PaymentAttemptRepository paymentAttempts;
    private final OrderSummaryQuery summaries;
    private final InventoryApi inventory;
    private final PaymentService payment;
    private final TransactionRunner transaction;
    private final Clock clock;

    public DefaultOrderApplicationService(
            OrderRepository orders,
            OrderNumberGenerator orderNumbers,
            PaymentAttemptRepository paymentAttempts,
            OrderSummaryQuery summaries,
            InventoryApi inventory,
            PaymentService payment,
            TransactionRunner transaction,
            Clock clock) {
        this.orders = orders;
        this.orderNumbers = orderNumbers;
        this.paymentAttempts = paymentAttempts;
        this.summaries = summaries;
        this.inventory = inventory;
        this.payment = payment;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public OrderView createOrder(CreateOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order =
                            Order.createDraft(
                                    orderNumbers.next(),
                                    new EmailAddress(command.customerEmail()),
                                    command.shippingAddress(),
                                    clock.instant());
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView addLine(AddOrderLineCommand command) {
        return transaction.call(
                () -> {
                    Order order = find(command.orderNumber());
                    // Đơn không sửa được thì dừng luôn, khỏi hỏi Inventory.
                    order.ensureEditable();
                    SellableProduct product =
                            inventory.getSellableProduct(new Sku(command.sku()));
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView addLines(AddOrderLinesCommand command) {
        return transaction.call(
                () -> {
                    Order order = find(command.orderNumber());
                    order.ensureEditable();
                    for (Line line : command.lines()) {
                        SellableProduct product =
                                inventory.getSellableProduct(new Sku(line.sku()));
                        order.addLine(
                                new ProductSnapshot(
                                        product.sku(), product.name(), product.price()),
                                new Quantity(line.quantity()));
                    }
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView removeLine(RemoveOrderLineCommand command) {
        return transaction.call(
                () -> {
                    Order order = find(command.orderNumber());
                    order.removeLine(new Sku(command.sku()));
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public ConfirmOrderResult confirm(ConfirmOrderCommand command) {
        return transaction.call(() -> confirmInTransaction(command));
    }

    private ConfirmOrderResult confirmInTransaction(ConfirmOrderCommand command) {
        Order order = lock(command.orderNumber());

        // Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ (R12).
        Optional<PaymentAttempt> earlierAttempt =
                paymentAttempts.findByKey(command.idempotencyKey());
        if (earlierAttempt.isPresent()) {
            return earlierResult(order, earlierAttempt.get());
        }

        // Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
        order.ensureCanBeConfirmed();
        List<StockRequest> goods = StockRequests.from(order);
        inventory.reserve(goods);

        PaymentService.ChargeResult chargeResult =
                payment.charge(command.idempotencyKey(), order.total(), command.paymentToken());

        return switch (chargeResult) {
            case PaymentService.ChargeResult.Approved(String paymentReference) -> {
                order.confirm(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(
                                command.idempotencyKey(), order.number(), paymentReference));
                yield new ConfirmOrderResult.Confirmed(OrderView.from(orders.save(order)));
            }
            case PaymentService.ChargeResult.Declined(String reason) -> {
                inventory.release(goods);
                order.markPaymentFailed();
                paymentAttempts.save(
                        PaymentAttempt.declined(
                                command.idempotencyKey(), order.number(), reason));
                orders.save(order);
                yield new ConfirmOrderResult.PaymentDeclined(order.number().value(), reason);
            }
        };
    }

    private static ConfirmOrderResult earlierResult(Order order, PaymentAttempt attempt) {
        if (!attempt.orderNumber().equals(order.number())) {
            throw new IdempotencyKeyReusedException();
        }
        if (attempt.isDeclined()) {
            return new ConfirmOrderResult.PaymentDeclined(
                    order.number().value(), attempt.declineReason());
        }
        return new ConfirmOrderResult.Confirmed(OrderView.from(order));
    }

    @Override
    public OrderView ship(ShipOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    order.ship();
                    inventory.deduct(StockRequests.from(order));
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView deliver(DeliverOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    order.deliver();
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView cancel(CancelOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    // Hoàn tiền lỗi thì exception làm rollback, đơn vẫn CONFIRMED (R14).
                    if (order.isPaidAndNotShipped()) {
                        inventory.release(StockRequests.from(order));
                        payment.refund(order.paymentReference(), order.total());
                    }
                    order.cancel();
                    return OrderView.from(orders.save(order));
                });
    }

    @Override
    public OrderView getOrder(GetOrderQuery query) {
        return transaction.call(() -> OrderView.from(find(query.orderNumber())));
    }

    /** Đường đọc riêng: không tải đơn, vì chẳng có quy tắc nào phải giữ khi chỉ liệt kê. */
    @Override
    public PageResult<OrderSummary> listOrders(ListOrdersQuery query) {
        return summaries.find(query.status(), query.page(), query.size());
    }

    private Order find(String orderNumber) {
        return orders.findByNumber(new OrderNumber(orderNumber))
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    /** Như trên, và khoá đơn đến hết transaction. */
    private Order lock(String orderNumber) {
        return orders.findByNumberForUpdate(new OrderNumber(orderNumber))
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }
}
