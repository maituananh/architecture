package com.example.shop.application.fake;

import com.example.shop.application.port.out.PaymentPort;
import com.example.shop.application.port.out.PaymentUnavailableException;
import java.util.ArrayList;
import java.util.List;

/** Cổng thanh toán trả lời đúng như test dặn, và ghi lại những lần được gọi. */
public class ScriptedPayment implements PaymentPort {

    public final List<Long> chargedAmounts = new ArrayList<>();
    public final List<Long> refundedAmounts = new ArrayList<>();

    private ChargeResult nextResult = new ChargeResult.Approved("PAY-1");
    private boolean unavailable;

    public void willDecline() {
        nextResult = new ChargeResult.Declined("Thẻ bị từ chối.");
    }

    public void willApprove() {
        nextResult = new ChargeResult.Approved("PAY-1");
    }

    public void willBeUnavailable() {
        unavailable = true;
    }

    @Override
    public ChargeResult charge(String idempotencyKey, long amount, String paymentToken) {
        failIfUnavailable();
        chargedAmounts.add(amount);
        return nextResult;
    }

    @Override
    public void refund(String paymentReference, long amount) {
        failIfUnavailable();
        refundedAmounts.add(amount);
    }

    private void failIfUnavailable() {
        if (unavailable) {
            throw new PaymentUnavailableException("Cổng thanh toán không trả lời.");
        }
    }
}
