package com.example.shop.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.payment.ChargeResult.Approved;
import com.example.shop.payment.ChargeResult.Declined;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Cổng thanh toán giả lập")
class FakePaymentClientTest {

    private final FakePaymentClient client = new FakePaymentClient();

    @Test
    @DisplayName("Gửi lại cùng key thì trả lại giao dịch cũ, không thu tiền lần hai")
    void remembersChargeByKey() {
        ChargeResult first = client.charge("key-1", 400_000, "tok_ok");
        ChargeResult second = client.charge("key-1", 400_000, "tok_ok");

        assertThat(first).isInstanceOf(Approved.class);
        assertThat(second).isEqualTo(first);
    }

    @Test
    @DisplayName("Key khác nhau là hai giao dịch khác nhau")
    void chargesAgainForNewKey() {
        assertThat(client.charge("key-1", 400_000, "tok_ok"))
                .isNotEqualTo(client.charge("key-2", 400_000, "tok_ok"));
    }

    @Test
    @DisplayName("Bị từ chối cũng là một kết quả và cũng được nhớ")
    void remembersDecline() {
        ChargeResult first = client.charge("key-1", 400_000, "tok_declined");

        assertThat(first).isInstanceOf(Declined.class);
        assertThat(client.charge("key-1", 400_000, "tok_ok")).isEqualTo(first);
    }

    @Test
    @DisplayName("Cổng hỏng thì chưa có giao dịch nào, gửi lại cùng key vẫn thu được")
    void forgetsFailedCall() {
        assertThatThrownBy(() -> client.charge("key-1", 400_000, "tok_error"))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(client.charge("key-1", 400_000, "tok_ok")).isInstanceOf(Approved.class);
    }

    @Test
    @DisplayName("Giao dịch thu bằng tok_refund_fails thì hoàn tiền sẽ lỗi")
    void failsToRefundOnDemand() {
        Approved refundable = (Approved) client.charge("key-1", 400_000, "tok_ok");
        Approved notRefundable = (Approved) client.charge("key-2", 400_000, "tok_refund_fails");

        client.refund(refundable.paymentReference(), 400_000);
        assertThatThrownBy(() -> client.refund(notRefundable.paymentReference(), 400_000))
                .isInstanceOf(PaymentUnavailableException.class);
    }
}
