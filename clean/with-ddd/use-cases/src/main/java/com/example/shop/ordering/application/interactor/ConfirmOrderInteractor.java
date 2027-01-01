package com.example.shop.ordering.application.interactor;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.StockRequest;
import com.example.shop.ordering.application.IdempotencyKeyReusedException;
import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.boundary.ConfirmOrderInputBoundary;
import com.example.shop.ordering.application.boundary.ConfirmOrderOutputBoundary;
import com.example.shop.ordering.application.gateway.OrderGateway;
import com.example.shop.ordering.application.gateway.PaymentAttemptGateway;
import com.example.shop.ordering.application.gateway.PaymentGateway;
import com.example.shop.ordering.application.gateway.PaymentGateway.ChargeResult;
import com.example.shop.ordering.application.model.OrderOutput;
import com.example.shop.ordering.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Class mẫu của khái niệm USE CASE INTERACTOR, cũng là APPLICATION SERVICE của DDD (case D12).
 *
 * <ul>
 *   <li>Là gì: người điều phối. Lấy aggregate, bảo nó làm, gọi ra ngoài, lưu lại. Không chứa quy tắc
 *       nghiệp vụ.
 *   <li>Vì sao cần: thứ tự các bước, transaction và việc chống thu tiền hai lần là chuyện của ứng dụng,
 *       không phải của đơn hàng.
 *   <li>Without-ddd: cùng method này còn tự kiểm tra trạng thái đơn, tự đếm dòng và gọi
 *       {@code setStatus}.
 *   <li>Đọc thêm: docs/khai-niem/4-clean.md, docs/khai-niem/3-ddd-chien-thuat.md.
 * </ul>
 *
 * <p>Sửa đơn và tồn kho (hai aggregate, hai context) trong một transaction. Điều này cố ý lệch lời
 * khuyên "mỗi transaction một aggregate" để giữ bài toán đơn giản; xem case D27.
 */
public class ConfirmOrderInteractor implements ConfirmOrderInputBoundary {

    private final OrderGateway orders;
    private final PaymentAttemptGateway paymentAttempts;
    private final InventoryApi inventory;
    private final PaymentGateway payment;
    private final TransactionRunner transaction;

    public ConfirmOrderInteractor(
            OrderGateway orders,
            PaymentAttemptGateway paymentAttempts,
            InventoryApi inventory,
            PaymentGateway payment,
            TransactionRunner transaction) {
        this.orders = orders;
        this.paymentAttempts = paymentAttempts;
        this.inventory = inventory;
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
        Order order = Orders.lock(orders, input.orderNumber());

        // Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ (R12).
        Optional<PaymentAttempt> earlierAttempt =
                paymentAttempts.findByKey(input.idempotencyKey());
        if (earlierAttempt.isPresent()) {
            return earlierResult(order, earlierAttempt.get());
        }

        // Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
        order.ensureCanBeConfirmed();
        List<StockRequest> goods = StockRequests.from(order);
        inventory.reserve(goods);

        ChargeResult chargeResult =
                payment.charge(input.idempotencyKey(), order.total(), input.paymentToken());

        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
                order.confirm(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(
                                input.idempotencyKey(), order.number(), paymentReference));
                yield confirmed(orders.save(order));
            }
            case ChargeResult.Declined(String reason) -> {
                inventory.release(goods);
                order.markPaymentFailed();
                paymentAttempts.save(
                        PaymentAttempt.declined(input.idempotencyKey(), order.number(), reason));
                orders.save(order);
                yield declined(order, reason);
            }
        };
    }

    private static Consumer<ConfirmOrderOutputBoundary> earlierResult(
            Order order, PaymentAttempt attempt) {
        if (!attempt.orderNumber().equals(order.number())) {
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
        String orderNumber = order.number().value();
        return output -> output.paymentDeclined(orderNumber, reason);
    }
}
