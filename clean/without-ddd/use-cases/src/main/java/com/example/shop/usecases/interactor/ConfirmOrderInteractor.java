package com.example.shop.usecases.interactor;

import com.example.shop.entities.Order;
import com.example.shop.entities.OrderStatus;
import com.example.shop.entities.PaymentAttempt;
import com.example.shop.entities.exception.IdempotencyKeyReusedException;
import com.example.shop.entities.exception.InvalidOrderStateException;
import com.example.shop.entities.exception.OrderEmptyException;
import com.example.shop.entities.exception.OrderNotFoundException;
import com.example.shop.usecases.boundary.ConfirmOrderInputBoundary;
import com.example.shop.usecases.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.usecases.gateway.OrderGateway;
import com.example.shop.usecases.gateway.PaymentAttemptGateway;
import com.example.shop.usecases.gateway.PaymentGateway;
import com.example.shop.usecases.gateway.PaymentGateway.ChargeResult;
import com.example.shop.usecases.gateway.TransactionRunner;
import com.example.shop.usecases.model.OrderOutput;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Class mẫu của khái niệm USE CASE INTERACTOR.
 *
 * <ul>
 *   <li>Là gì: class thực hiện đúng một việc người dùng muốn làm.
 *   <li>Vì sao cần: mở thư mục {@code interactor} là thấy hệ thống làm được những việc gì.
 *   <li>Hexagonal xử lý ở đâu: {@code ConfirmOrderService}, cùng các bước.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md.
 * </ul>
 *
 * <p>Vẫn là Transaction Script: {@link Order} chỉ chứa dữ liệu. Entities của Martin vốn chứa quy tắc
 * nghiệp vụ; bản này cố ý chưa làm vậy, xem clean/with-ddd.
 */
public class ConfirmOrderInteractor implements ConfirmOrderInputBoundary {

    private final OrderGateway orders;
    private final PaymentAttemptGateway paymentAttempts;
    private final StockOperations stock;
    private final PaymentGateway payment;
    private final TransactionRunner transaction;

    public ConfirmOrderInteractor(
            OrderGateway orders,
            PaymentAttemptGateway paymentAttempts,
            StockOperations stock,
            PaymentGateway payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.paymentAttempts = paymentAttempts;
        this.stock = stock;
        this.payment = payment;
        this.transaction = transaction;
    }

    @Override
    public void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output) {
        // Transaction trả về "việc cần báo", báo sau khi commit. Nhờ vậy presenter không bao giờ nhận
        // một kết quả rồi bị rollback.
        Consumer<ConfirmOrderOutputBoundary> outcome =
                transaction.call(() -> confirmInTransaction(input));
        outcome.accept(output);
    }

    private Consumer<ConfirmOrderOutputBoundary> confirmInTransaction(ConfirmOrderInput input) {
        // 1. Khoá đơn trước tiên. Hai yêu cầu cho cùng một đơn sẽ lần lượt đi qua, không chen nhau.
        Order order =
                orders.findByNumberForUpdate(input.orderNumber())
                        .orElseThrow(() -> new OrderNotFoundException(input.orderNumber()));

        // 2. Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ.
        Optional<PaymentAttempt> earlierAttempt =
                paymentAttempts.findByKey(input.idempotencyKey());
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
                payment.charge(input.idempotencyKey(), order.getTotal(), input.paymentToken());

        // 6 và 7. Ghi lại kết quả.
        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentReference(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(
                                input.idempotencyKey(),
                                order.getOrderNumber(),
                                paymentReference));
                orders.save(order);
                yield confirmed(order);
            }
            case ChargeResult.Declined(String reason) -> {
                stock.release(order);
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                paymentAttempts.save(
                        PaymentAttempt.declined(
                                input.idempotencyKey(), order.getOrderNumber(), reason));
                orders.save(order);
                yield declined(order, reason);
            }
        };
    }

    private static Consumer<ConfirmOrderOutputBoundary> earlierResult(
            Order order, PaymentAttempt attempt) {
        if (!attempt.orderNumber().equals(order.getOrderNumber())) {
            throw new IdempotencyKeyReusedException();
        }
        return attempt.isDeclined()
                ? declined(order, attempt.declineReason())
                : confirmed(order);
    }

    private static Consumer<ConfirmOrderOutputBoundary> confirmed(Order order) {
        OrderOutput result = OrderOutput.from(order);
        return output -> output.confirmed(result);
    }

    private static Consumer<ConfirmOrderOutputBoundary> declined(Order order, String reason) {
        String orderNumber = order.getOrderNumber();
        return output -> output.paymentDeclined(orderNumber, reason);
    }
}
