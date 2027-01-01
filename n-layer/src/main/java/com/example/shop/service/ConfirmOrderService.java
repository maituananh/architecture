package com.example.shop.service;

import com.example.shop.dto.OrderResponse;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderStatus;
import com.example.shop.entity.PaymentAttempt;
import com.example.shop.error.BusinessException;
import com.example.shop.error.ErrorCode;
import com.example.shop.payment.ChargeResult;
import com.example.shop.payment.PaymentGateway;
import com.example.shop.repository.OrderJpaRepository;
import com.example.shop.repository.PaymentAttemptJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Một việc: xác nhận đơn. Tách ra từ OrderService. */
@Service
public class ConfirmOrderService {

    private final OrderJpaRepository orders;
    private final PaymentAttemptJpaRepository paymentAttempts;
    private final InventoryService inventoryService;
    private final PaymentGateway paymentClient;

    public ConfirmOrderService(
            OrderJpaRepository orders,
            PaymentAttemptJpaRepository paymentAttempts,
            InventoryService inventoryService,
            PaymentGateway paymentClient) {
        this.orders = orders;
        this.paymentAttempts = paymentAttempts;
        this.inventoryService = inventoryService;
        this.paymentClient = paymentClient;
    }

    /**
     * Xác nhận đơn: giữ hàng, thu tiền, lưu đơn. Tất cả trong một transaction.
     *
     * <p>Thứ tự các bước là có chủ ý, xem docs/03-n-layer.md.
     */
    @Transactional
    public ConfirmOrderResult confirm(
            String orderNumber, String idempotencyKey, String paymentToken) {
        // 1. Khoá đơn trước tiên. Hai yêu cầu cho cùng một đơn sẽ lần lượt đi qua, không chen nhau.
        Order order =
                orders.findForUpdate(orderNumber)
                        .orElseThrow(
                                () ->
                                        new BusinessException(
                                                ErrorCode.ORDER_NOT_FOUND,
                                                "Không có đơn " + orderNumber + "."));

        // 2. Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ.
        Optional<PaymentAttempt> earlierAttempt = paymentAttempts.findById(idempotencyKey);
        if (earlierAttempt.isPresent()) {
            return earlierResult(order, earlierAttempt.get());
        }

        // 3. Đơn có xác nhận được không?
        if (order.getStatus() != OrderStatus.DRAFT
                && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
            throw new BusinessException(
                    ErrorCode.INVALID_ORDER_STATE,
                    "Không thể xác nhận đơn "
                            + orderNumber
                            + " khi đơn đang ở trạng thái "
                            + order.getStatus()
                            + ".");
        }
        if (order.getLines().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.ORDER_EMPTY, "Đơn " + orderNumber + " chưa có sản phẩm nào.");
        }

        // 4. Giữ hàng trước khi thu tiền, để không thu tiền của đơn không có hàng.
        inventoryService.reserve(order.quantityBySku());

        // 5. Thu tiền. Cổng thanh toán hỏng thì exception làm rollback mọi thứ ở trên.
        ChargeResult chargeResult =
                paymentClient.charge(idempotencyKey, order.getTotal(), paymentToken);

        // 6 và 7. Ghi lại kết quả.
        return switch (chargeResult) {
            case ChargeResult.Approved(String paymentReference) -> {
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentReference(paymentReference);
                paymentAttempts.save(
                        PaymentAttempt.approved(idempotencyKey, orderNumber, paymentReference));
                OrderResponse saved = OrderResponse.from(orders.saveAndFlush(order));
                yield new ConfirmOrderResult.Confirmed(saved);
            }
            case ChargeResult.Declined(String reason) -> {
                inventoryService.release(order.quantityBySku());
                order.setStatus(OrderStatus.PAYMENT_FAILED);
                paymentAttempts.save(PaymentAttempt.declined(idempotencyKey, orderNumber, reason));
                orders.saveAndFlush(order);
                yield new ConfirmOrderResult.PaymentDeclined(orderNumber, reason);
            }
        };
    }

    private static ConfirmOrderResult earlierResult(Order order, PaymentAttempt attempt) {
        if (!attempt.getOrderNumber().equals(order.getOrderNumber())) {
            throw new BusinessException(
                    ErrorCode.IDEMPOTENCY_KEY_REUSED,
                    "Idempotency-Key này đã dùng cho một đơn khác.");
        }
        if (attempt.isDeclined()) {
            return new ConfirmOrderResult.PaymentDeclined(
                    order.getOrderNumber(), attempt.getDeclineReason());
        }
        return new ConfirmOrderResult.Confirmed(OrderResponse.from(order));
    }
}
