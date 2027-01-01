package com.example.shop.adapter.payment.legacy;

import com.example.shop.ordering.application.port.out.PaymentPort;
import com.example.shop.sharedkernel.Money;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Cắm LegacyPay vào {@link PaymentPort}. Bật bằng {@code shop.payment.provider=legacy}.
 *
 * <p>Class mẫu của ADAPTER (chương 8), chữ O trong SOLID (chương 5) và ANTI-CORRUPTION LAYER (case D18, chương 37).
 * Bản không DDD không có phần này.
 */
@Component
@ConditionalOnProperty(name = "shop.payment.provider", havingValue = "legacy")
class LegacyPaymentAdapter implements PaymentPort {

    private final LegacyPaySystem legacyPay = new LegacyPaySystem();
    private final LegacyPaymentTranslator translator = new LegacyPaymentTranslator();

    @Override
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        LegacyPayRequest request = translator.toRequest(idempotencyKey, amount, paymentToken);
        return translator.toChargeResult(legacyPay.doTrx(request));
    }

    @Override
    public void refund(String paymentReference, Money amount) {
        translator.checkReversal(
                legacyPay.doReversal(paymentReference, translator.toAmount(amount)));
    }
}
