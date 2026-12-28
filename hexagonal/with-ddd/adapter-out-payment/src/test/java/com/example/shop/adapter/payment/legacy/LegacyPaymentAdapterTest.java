package com.example.shop.adapter.payment.legacy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult;
import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult.Approved;
import com.example.shop.ordering.application.port.out.PaymentPort.ChargeResult.Declined;
import com.example.shop.ordering.application.port.out.PaymentUnavailableException;
import com.example.shop.sharedkernel.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Lớp chống nhiễm trước cổng LegacyPay")
class LegacyPaymentAdapterTest {

    private final LegacyPaymentTranslator translator = new LegacyPaymentTranslator();
    private final LegacyPaymentAdapter payment = new LegacyPaymentAdapter();

    @Test
    @DisplayName("D18: Tiền của mình được đổi sang chuỗi theo kiểu LegacyPay")
    void writesTheAmountAsText() {
        LegacyPayRequest request =
                translator.toRequest("key-1", new Money(400_000), "tok_ok");

        assertThat(request.amt()).isEqualTo("400000.00");
        assertThat(request.merchRef()).isEqualTo("key-1");
    }

    @Test
    @DisplayName("D18: Mã 00 là thu được tiền, 51 là bị từ chối")
    void translatesResponseCodes() {
        assertThat(translator.toChargeResult(new LegacyPayResponse("00", "LP1")))
                .isEqualTo(new Approved("LP1"));
        assertThat(translator.toChargeResult(new LegacyPayResponse("51", null)))
                .isInstanceOf(Declined.class);
    }

    @Test
    @DisplayName("D18: Mã 91 và mã lạ đều nghĩa là không biết đã thu được hay chưa")
    void treatsOtherCodesAsUnavailable() {
        for (String code : new String[] {"91", "XX"}) {
            assertThatThrownBy(
                            () -> translator.toChargeResult(new LegacyPayResponse(code, null)))
                    .isInstanceOf(PaymentUnavailableException.class);
        }
    }

    @Test
    @DisplayName("D18: Qua lớp dịch, LegacyPay giữ đúng lời hứa của PaymentPort")
    void keepsThePortPromises() {
        ChargeResult first = payment.charge("key-1", new Money(400_000), "tok_ok");
        ChargeResult second = payment.charge("key-1", new Money(400_000), "tok_ok");
        assertThat(second).isEqualTo(first);

        Approved notRefundable =
                (Approved) payment.charge("key-2", new Money(400_000), "tok_refund_fails");
        payment.refund(((Approved) first).paymentReference(), new Money(400_000));
        assertThatThrownBy(
                        () ->
                                payment.refund(
                                        notRefundable.paymentReference(), new Money(400_000)))
                .isInstanceOf(PaymentUnavailableException.class);
    }
}
