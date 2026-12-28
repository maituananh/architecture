package com.example.shop.ordering.application.service;

import com.example.shop.application.TransactionRunner;
import com.example.shop.inventory.api.InventoryApi;
import com.example.shop.inventory.api.StockRequest;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.application.IdempotencyKeyReusedException;
import com.example.shop.ordering.application.PaymentAttempt;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase;
import com.example.shop.ordering.application.port.out.OrderNoticePublisher;
import com.example.shop.ordering.application.port.out.OrderRepository;
import com.example.shop.ordering.application.port.out.PaymentAttemptRepository;
import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult;
import com.example.shop.ordering.application.view.OrderView;
import com.example.shop.ordering.domain.Order;
import com.example.shop.ordering.domain.OrderConfirmed;
import com.example.shop.ordering.domain.OrderEvent;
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
 *   <li>Without-ddd: cùng method này còn tự kiểm tra trạng thái đơn, tự đếm dòng và gọi
 *       {@code setStatus}.
 * </ul>
 *
 * <p>Sửa đơn và tồn kho (hai aggregate, hai context) trong một transaction. Điều này cố ý lệch lời
 * khuyên "mỗi transaction một aggregate" để giữ bài toán đơn giản; xem case D27.
 */
public class ConfirmOrderService implements ConfirmOrderUseCase {

    private final OrderRepository orders;
    private final PaymentAttemptRepository paymentAttempts;
    private final InventoryApi inventory;
    private final PaymentPort payment;
    private final OrderNoticePublisher notices;
    private final TransactionRunner transaction;

    public ConfirmOrderService(
            OrderRepository orders,
            PaymentAttemptRepository paymentAttempts,
            InventoryApi inventory,
            PaymentPort payment,
            OrderNoticePublisher notices,
            TransactionRunner transaction) {
        this.orders = orders;
        this.paymentAttempts = paymentAttempts;
        this.inventory = inventory;
        this.payment = payment;
        this.notices = notices;
        this.transaction = transaction;
    }

    @Override
    public ConfirmOrderResult confirm(ConfirmOrderCommand command) {
        return transaction.call(() -> confirmInTransaction(command));
    }

    private ConfirmOrderResult confirmInTransaction(ConfirmOrderCommand command) {
        Order order = Orders.lock(orders, command.orderNumber());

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

        ChargeResult chargeResult =
                payment.charge(command.idempotencyKey(), order.total(), command.paymentToken());

        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
                order.confirm(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(
                                command.idempotencyKey(), order.number(), paymentReference));
                Order saved = orders.save(order);
                publishNotices(order);
                yield new ConfirmOrderResult.Confirmed(OrderView.from(saved));
            }
            case ChargeResult.Declined(String reason) -> {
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

    /**
     * Đổi Domain Event (của riêng Ordering) thành Integration Event (cho bên ngoài). Gọi ngay trong
     * transaction; bên nhận tự chờ commit xong mới làm.
     */
    private void publishNotices(Order order) {
        for (OrderEvent event : order.pullEvents()) {
            switch (event) {
                case OrderConfirmed confirmed ->
                        notices.publish(
                                new OrderConfirmedNotice(
                                        confirmed.orderNumber().value(),
                                        confirmed.customerEmail().value(),
                                        confirmed.total().amount()));
            }
        }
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
}
