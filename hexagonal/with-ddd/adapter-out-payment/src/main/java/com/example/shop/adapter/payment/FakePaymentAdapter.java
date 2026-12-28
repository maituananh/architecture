package com.example.shop.adapter.payment;

import com.example.shop.sharedkernel.Money;
import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult.Approved;
import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult.Declined;
import com.example.shop.ordering.application.port.out.PaymentUnavailableException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Cổng thanh toán giả lập, cắm vào {@link PaymentPort}. Kết quả do paymentToken quyết định:
 *
 * <ul>
 *   <li>{@code tok_ok}: thu được tiền
 *   <li>{@code tok_refund_fails}: thu được tiền, nhưng sau này hoàn tiền sẽ lỗi
 *   <li>{@code tok_error}: cổng hỏng
 *   <li>còn lại, gồm {@code tok_declined}: bị từ chối
 * </ul>
 *
 * <p>Giống cổng thật ở một điểm quan trọng: nhớ kết quả theo Idempotency-Key, nên gọi lại cùng key
 * không thu tiền lần hai. Chỉ nhớ trong bộ nhớ, khởi động lại là mất.
 */
@Component
@ConditionalOnProperty(
        name = "shop.payment.provider",
        havingValue = "fake",
        matchIfMissing = true)
class FakePaymentAdapter implements PaymentPort {

    private static final Logger log = LoggerFactory.getLogger(FakePaymentAdapter.class);

    private static final String NOT_REFUNDABLE_PREFIX = "PAY-NOREFUND-";

    private final Map<String, ChargeResult> resultsByKey = new ConcurrentHashMap<>();

    @Override
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        if (paymentToken.equals("tok_error")) {
            throw new PaymentUnavailableException("Cổng thanh toán không trả lời.");
        }
        return resultsByKey.computeIfAbsent(idempotencyKey, key -> decide(amount, paymentToken));
    }

    @Override
    public void refund(String paymentReference, Money amount) {
        if (paymentReference.startsWith(NOT_REFUNDABLE_PREFIX)) {
            throw new PaymentUnavailableException("Cổng thanh toán không hoàn được tiền.");
        }
        log.info("Hoàn {} đồng của giao dịch {}", amount.amount(), paymentReference);
    }

    private static ChargeResult decide(Money amount, String paymentToken) {
        return switch (paymentToken) {
            case "tok_ok" -> approve("PAY-", amount);
            case "tok_refund_fails" -> approve(NOT_REFUNDABLE_PREFIX, amount);
            default -> new Declined("Thẻ bị từ chối.");
        };
    }

    private static Approved approve(String prefix, Money amount) {
        String paymentReference = prefix + UUID.randomUUID();
        log.info("Thu {} đồng, giao dịch {}", amount.amount(), paymentReference);
        return new Approved(paymentReference);
    }
}
