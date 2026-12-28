package com.example.shop.adapter.payment.legacy;

import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult;
import com.example.shop.ordering.application.port.out.PaymentUnavailableException;
import com.example.shop.sharedkernel.Money;

/**
 * Dịch giữa từ ngữ của mình và từ ngữ của LegacyPay.
 *
 * <p>Class mẫu của khái niệm ANTICORRUPTION LAYER (case D18).
 *
 * <ul>
 *   <li>Là gì: một lớp dịch đứng giữa mô hình của mình và một hệ thống ngoài. Từ ngữ của họ (mã
 *       {@code 00}, {@code 51}, số tiền dạng chuỗi) dừng lại ở package này.
 *   <li>Vì sao cần: nếu dùng thẳng mô hình của họ (kiểu CONFORMIST) thì use case sẽ đầy những câu so
 *       sánh {@code "51"}, và đổi cổng thanh toán là phải sửa lõi.
 *   <li>Without-ddd: cũng có {@code PaymentPort}, nên lớp dịch đặt được ở cùng chỗ. Đây là lợi ích của
 *       kiến trúc Hexagonal; DDD góp phần đặt tên và lý do.
 * </ul>
 */
class LegacyPaymentTranslator {

    private static final String SUCCESS = "00";
    private static final String INSUFFICIENT_FUNDS = "51";

    LegacyPayRequest toRequest(String idempotencyKey, Money amount, String paymentToken) {
        return new LegacyPayRequest(idempotencyKey, toAmount(amount), paymentToken);
    }

    /** VND không có phần lẻ, nhưng LegacyPay vẫn đòi hai số sau dấu chấm. */
    String toAmount(Money money) {
        return money.amount() + ".00";
    }

    ChargeResult toChargeResult(LegacyPayResponse response) {
        return switch (response.rspCd()) {
            case SUCCESS -> new ChargeResult.Approved(response.trxNo());
            case INSUFFICIENT_FUNDS -> new ChargeResult.Declined("Thẻ bị từ chối.");
            // Mã lạ cũng coi là không biết kết quả: đoán "bị từ chối" có thể làm mất dấu tiền đã thu.
            default -> throw unavailable(response);
        };
    }

    void checkReversal(LegacyPayResponse response) {
        if (!response.rspCd().equals(SUCCESS)) {
            throw unavailable(response);
        }
    }

    private static PaymentUnavailableException unavailable(LegacyPayResponse response) {
        return new PaymentUnavailableException(
                "LegacyPay không xử lý được, mã " + response.rspCd() + ".");
    }
}
