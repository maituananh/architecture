package com.example.shop.application.service;

import com.example.shop.application.port.in.ConfirmOrderUseCase;
import com.example.shop.application.port.out.OrderRepository;
import com.example.shop.application.port.out.PaymentAttemptRepository;
import com.example.shop.application.port.out.PaymentPort;
import com.example.shop.application.port.out.PaymentPort.ChargeResult;
import com.example.shop.application.port.out.TransactionRunner;
import com.example.shop.application.view.OrderView;
import com.example.shop.domain.Order;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.PaymentAttempt;
import com.example.shop.domain.exception.IdempotencyKeyReusedException;
import com.example.shop.domain.exception.InvalidOrderStateException;
import com.example.shop.domain.exception.OrderEmptyException;
import com.example.shop.domain.exception.OrderNotFoundException;
import java.util.Optional;

/**
 * Class mẫu của khái niệm TRANSACTION SCRIPT trong kiến trúc Hexagonal.
 *
 * <ul>
 *   <li>Là gì: cả use case là một kịch bản chạy từ trên xuống. {@link Order} chỉ chứa dữ liệu.
 *   <li>Vì sao viết vậy: bản without-ddd chỉ đổi kiến trúc, giữ nguyên cách viết quy tắc của N-Layer.
 *       So với {@code OrderService.confirm} của N-Layer, các bước y hệt; khác ở chỗ mọi thứ bên ngoài
 *       đều đi qua port.
 *   <li>Đọc thêm: docs/khai-niem/2-hexagonal.md.
 * </ul>
 */
public class ConfirmOrderService implements ConfirmOrderUseCase {

    private final OrderRepository orders;
    private final PaymentAttemptRepository paymentAttempts;
    private final StockOperations stock;
    private final PaymentPort payment;
    private final TransactionRunner transaction;

    public ConfirmOrderService(
            OrderRepository orders,
            PaymentAttemptRepository paymentAttempts,
            StockOperations stock,
            PaymentPort payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.paymentAttempts = paymentAttempts;
        this.stock = stock;
        this.payment = payment;
        this.transaction = transaction;
    }

    @Override
    public ConfirmOrderResult confirm(ConfirmOrderCommand command) {
        return transaction.call(() -> confirmInTransaction(command));
    }

    private ConfirmOrderResult confirmInTransaction(ConfirmOrderCommand command) {
        // 1. Khoá đơn trước tiên. Hai yêu cầu cho cùng một đơn sẽ lần lượt đi qua, không chen nhau.
        Order order =
                orders.findByNumberForUpdate(command.orderNumber())
                        .orElseThrow(() -> new OrderNotFoundException(command.orderNumber()));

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
        ChargeResult chargeResult =
                payment.charge(command.idempotencyKey(), order.getTotal(), command.paymentToken());

        // 6 và 7. Ghi lại kết quả.
        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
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
            case ChargeResult.Declined(String reason) -> {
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
}
