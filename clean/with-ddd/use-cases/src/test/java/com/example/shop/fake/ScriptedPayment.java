package com.example.shop.fake;

import com.example.shop.ordering.application.gateway.PaymentGateway;
import com.example.shop.ordering.application.gateway.PaymentUnavailableException;
import com.example.shop.sharedkernel.Money;
import java.util.ArrayList;
import java.util.List;

/** Cổng thanh toán trả lời đúng như test dặn, và ghi lại những lần được gọi. */
public class ScriptedPayment implements PaymentGateway {

    public final List<Long> chargedAmounts = new ArrayList<>();
    public final List<Long> refundedAmounts = new ArrayList<>();

    private ChargeResult nextResult = new ChargeResult.Approved("PAY-1");
    private boolean unavailable;

    public void willDecline() {
        nextResult = new ChargeResult.Declined("Thẻ bị từ chối.");
    }

    public void willBeUnavailable() {
        unavailable = true;
    }

    @Override
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        failIfUnavailable();
        chargedAmounts.add(amount.amount());
        return nextResult;
    }

    @Override
    public void refund(String paymentReference, Money amount) {
        failIfUnavailable();
        refundedAmounts.add(amount.amount());
    }

    private void failIfUnavailable() {
        if (unavailable) {
            throw new PaymentUnavailableException("Cổng thanh toán không trả lời.");
        }
    }
}
