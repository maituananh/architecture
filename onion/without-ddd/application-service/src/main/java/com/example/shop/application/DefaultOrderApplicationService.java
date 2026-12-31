package com.example.shop.application;

import com.example.shop.application.view.OrderSummary;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.model.Order;
import com.example.shop.domain.model.OrderLine;
import com.example.shop.domain.model.OrderStatus;
import com.example.shop.domain.model.PaymentAttempt;
import com.example.shop.domain.model.Product;
import com.example.shop.domain.model.exception.IdempotencyKeyReusedException;
import com.example.shop.domain.model.exception.InvalidOrderStateException;
import com.example.shop.domain.model.exception.OrderEmptyException;
import com.example.shop.domain.model.exception.OrderLineNotFoundException;
import com.example.shop.domain.model.exception.OrderNotEditableException;
import com.example.shop.domain.model.exception.OrderNotFoundException;
import com.example.shop.domain.model.exception.ProductDiscontinuedException;
import com.example.shop.domain.model.exception.ProductNotFoundException;
import com.example.shop.domain.model.exception.QuantityLimitExceededException;
import com.example.shop.domain.service.OrderNumberGenerator;
import com.example.shop.domain.service.OrderRepository;
import com.example.shop.domain.service.PageResult;
import com.example.shop.domain.service.PaymentAttemptRepository;
import com.example.shop.domain.service.ProductRepository;
import java.time.Clock;
import java.util.Optional;

/**
 * Class mẫu của khái niệm TRANSACTION SCRIPT trong kiến trúc Onion.
 *
 * <ul>
 *   <li>Là gì: mỗi use case là một method chạy từ trên xuống. {@link Order} chỉ chứa dữ liệu.
 *   <li>Vì sao viết vậy: bản without-ddd chỉ đổi kiến trúc, giữ nguyên cách viết quy tắc. Onion của
 *       Palermo đặt hành vi trong domain model; bản này cố ý chưa làm vậy, xem onion/with-ddd.
 *   <li>Hexagonal xử lý ở đâu: các bước y hệt, nằm rải ở chín class {@code *Service}.
 * </ul>
 */
public class DefaultOrderApplicationService implements OrderApplicationService {

    private static final int MAX_QUANTITY_PER_LINE = 10_000;

    private final OrderRepository orders;
    private final ProductRepository products;
    private final PaymentAttemptRepository paymentAttempts;
    private final OrderNumberGenerator orderNumbers;
    private final OrderSummaryQuery summaries;
    private final StockOperations stock;
    private final PaymentService payment;
    private final TransactionRunner transaction;
    private final Clock clock;

    public DefaultOrderApplicationService(
            OrderRepository orders,
            ProductRepository products,
            PaymentAttemptRepository paymentAttempts,
            OrderNumberGenerator orderNumbers,
            OrderSummaryQuery summaries,
            StockOperations stock,
            PaymentService payment,
            TransactionRunner transaction,
            Clock clock) {
        this.orders = orders;
        this.products = products;
        this.paymentAttempts = paymentAttempts;
        this.orderNumbers = orderNumbers;
        this.summaries = summaries;
        this.stock = stock;
        this.payment = payment;
        this.transaction = transaction;
        this.clock = clock;
    }

    @Override
    public OrderView createOrder(CreateOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order =
                            new Order(
                                    orderNumbers.next(),
                                    command.customerEmail(),
                                    command.shippingAddress(),
                                    clock.instant());
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    @Override
    public OrderView addLine(AddOrderLineCommand command) {
        return transaction.call(() -> add(command));
    }

    @Override
    public OrderView addLines(AddOrderLinesCommand command) {
        return transaction.call(
                () -> {
                    Order order = find(command.orderNumber());
                    requireDraft(order);
                    for (Line line : command.lines()) {
                        appendLine(order, line.sku(), line.quantity());
                    }
                    OrderTotals.recalculate(order);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    private OrderView add(AddOrderLineCommand command) {
        Order order = find(command.orderNumber());
        requireDraft(order);
        appendLine(order, command.sku(), command.quantity());
        OrderTotals.recalculate(order);
        orders.save(order);
        return OrderView.from(order);
    }

    /** Luật R4, R5 và cộng dồn, dùng chung cho thêm một dòng và thêm nhiều dòng. */
    private void appendLine(Order order, String sku, int quantity) {
        Product product =
                products.findBySku(sku)
                        .orElseThrow(() -> new ProductNotFoundException(sku));
        if (product.isDiscontinued()) {
            throw new ProductDiscontinuedException(sku);
        }

        Optional<OrderLine> existingLine =
                order.getLines().stream()
                        .filter(line -> line.getSku().equals(sku))
                        .findFirst();
        // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
        long newQuantity =
                (long) existingLine.map(OrderLine::getQuantity).orElse(0) + quantity;
        if (quantity < 1 || newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new QuantityLimitExceededException(MAX_QUANTITY_PER_LINE);
        }

        if (existingLine.isPresent()) {
            // Chỉ đổi số lượng. Đơn giá vẫn là giá của lần thêm đầu tiên.
            existingLine.get().setQuantity((int) newQuantity);
        } else {
            order.getLines()
                    .add(
                            new OrderLine(
                                    product.getSku(),
                                    product.getName(),
                                    product.getPrice(),
                                    quantity));
        }
    }

    @Override
    public OrderView removeLine(RemoveOrderLineCommand command) {
        return transaction.call(
                () -> {
                    Order order = find(command.orderNumber());
                    requireDraft(order);
                    boolean removed =
                            order.getLines()
                                    .removeIf(line -> line.getSku().equals(command.sku()));
                    if (!removed) {
                        throw new OrderLineNotFoundException(command.orderNumber(), command.sku());
                    }
                    OrderTotals.recalculate(order);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    @Override
    public ConfirmOrderResult confirm(ConfirmOrderCommand command) {
        return transaction.call(() -> confirmInTransaction(command));
    }

    private ConfirmOrderResult confirmInTransaction(ConfirmOrderCommand command) {
        // 1. Khoá đơn trước tiên. Hai yêu cầu cho cùng một đơn sẽ lần lượt đi qua, không chen nhau.
        Order order = lock(command.orderNumber());

        // 2. Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ.
        Optional<PaymentAttempt> earlierAttempt =
                paymentAttempts.findByKey(command.idempotencyKey());
        if (earlierAttempt.isPresent()) {
            return earlierResult(order, earlierAttempt.get());
        }

        // 3. Đơn có xác nhận được không?
        if (order.getStatus() != OrderStatus.DRAFT
                && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
            throw new InvalidOrderStateException(
                    "xác nhận", order.getOrderNumber(), order.getStatus());
        }
        if (order.getLines().isEmpty()) {
            throw new OrderEmptyException(order.getOrderNumber());
        }

        // 4. Giữ hàng trước khi thu tiền, để không thu tiền của đơn không có hàng.
        stock.reserve(order);

        // 5. Thu tiền. Cổng thanh toán hỏng thì exception làm rollback mọi thứ ở trên.
        PaymentService.ChargeResult chargeResult =
                payment.charge(command.idempotencyKey(), order.getTotal(), command.paymentToken());

        // 6 và 7. Ghi lại kết quả.
        return switch (chargeResult) {
            case PaymentService.ChargeResult.Approved(String paymentReference) -> {
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentReference(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(
                                command.idempotencyKey(),
                                order.getOrderNumber(),
                                paymentReference));
                orders.save(order);
                yield new ConfirmOrderResult.Confirmed(OrderView.from(order));
            }
            case PaymentService.ChargeResult.Declined(String reason) -> {
                stock.release(order);
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                paymentAttempts.save(
                        PaymentAttempt.declined(
                                command.idempotencyKey(), order.getOrderNumber(), reason));
                orders.save(order);
                yield new ConfirmOrderResult.PaymentDeclined(order.getOrderNumber(), reason);
            }
        };
    }

    private static ConfirmOrderResult earlierResult(Order order, PaymentAttempt attempt) {
        if (!attempt.orderNumber().equals(order.getOrderNumber())) {
            throw new IdempotencyKeyReusedException();
        }
        if (attempt.isDeclined()) {
            return new ConfirmOrderResult.PaymentDeclined(
                    order.getOrderNumber(), attempt.declineReason());
        }
        return new ConfirmOrderResult.Confirmed(OrderView.from(order));
    }

    @Override
    public OrderView ship(ShipOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    if (order.getStatus() != OrderStatus.CONFIRMED) {
                        throw new InvalidOrderStateException(
                                "xuất giao", order.getOrderNumber(), order.getStatus());
                    }
                    stock.deduct(order);
                    order.setStatus(OrderStatus.SHIPPED);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    @Override
    public OrderView deliver(DeliverOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    if (order.getStatus() != OrderStatus.SHIPPED) {
                        throw new InvalidOrderStateException(
                                "giao xong", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.DELIVERED);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    @Override
    public OrderView cancel(CancelOrderCommand command) {
        return transaction.call(
                () -> {
                    Order order = lock(command.orderNumber());
                    switch (order.getStatus()) {
                        case DRAFT, PAYMENT_FAILED -> {
                            // Chưa giữ hàng, chưa thu tiền, nên không có gì phải trả lại.
                        }
                        case CONFIRMED -> {
                            stock.release(order);
                            // Hoàn tiền lỗi thì exception làm rollback cả việc trả hàng.
                            payment.refund(order.getPaymentReference(), order.getTotal());
                        }
                        case SHIPPED, DELIVERED, CANCELLED ->
                                throw new InvalidOrderStateException(
                                        "huỷ", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    orders.save(order);
                    return OrderView.from(order);
                });
    }

    @Override
    public OrderView getOrder(GetOrderQuery query) {
        return transaction.call(() -> OrderView.from(find(query.orderNumber())));
    }

    /** Đường tắt cho việc đọc: không tải đơn, vì chẳng có quy tắc nào phải giữ khi chỉ liệt kê. */
    @Override
    public PageResult<OrderSummary> listOrders(ListOrdersQuery query) {
        return summaries.find(query.status(), query.page(), query.size());
    }

    private Order find(String orderNumber) {
        return orders.findByNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    private Order lock(String orderNumber) {
        return orders.findByNumberForUpdate(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    private static void requireDraft(Order order) {
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
    }
}
