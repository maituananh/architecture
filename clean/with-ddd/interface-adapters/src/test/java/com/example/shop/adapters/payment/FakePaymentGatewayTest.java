package com.example.shop.adapters.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.example.shop.ordering.application.gateway.PaymentGateway.ChargeResult;
import com.example.shop.ordering.application.gateway.PaymentGateway.ChargeResult.Approved;
import com.example.shop.ordering.application.gateway.PaymentGateway.ChargeResult.Declined;
import com.example.shop.ordering.application.gateway.PaymentUnavailableException;
import com.example.shop.sharedkernel.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Cổng thanh toán giả lập")
class FakePaymentGatewayTest {

    private final FakePaymentGateway payment = new FakePaymentGateway();

    @Test
    @DisplayName("Gửi lại cùng key thì trả lại giao dịch cũ, không thu tiền lần hai")
    void remembersChargeByKey() {
        ChargeResult first = payment.charge("key-1", new Money(400_000), "tok_ok");
        ChargeResult second = payment.charge("key-1", new Money(400_000), "tok_ok");

        assertThat(first).isInstanceOf(Approved.class);
        assertThat(second).isEqualTo(first);
    }

    @Test
    @DisplayName("Key khác nhau là hai giao dịch khác nhau")
    void chargesAgainForNewKey() {
        assertThat(payment.charge("key-1", new Money(400_000), "tok_ok"))
                .isNotEqualTo(payment.charge("key-2", new Money(400_000), "tok_ok"));
    }

    @Test
    @DisplayName("Bị từ chối cũng là một kết quả và cũng được nhớ")
    void remembersDecline() {
        ChargeResult first = payment.charge("key-1", new Money(400_000), "tok_declined");

        assertThat(first).isInstanceOf(Declined.class);
        assertThat(payment.charge("key-1", new Money(400_000), "tok_ok")).isEqualTo(first);
    }

    @Test
    @DisplayName("Cổng hỏng thì chưa có giao dịch nào, gửi lại cùng key vẫn thu được")
    void forgetsFailedCall() {
        assertThatThrownBy(() -> payment.charge("key-1", new Money(400_000), "tok_error"))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(payment.charge("key-1", new Money(400_000), "tok_ok")).isInstanceOf(Approved.class);
    }

    @Test
    @DisplayName("Giao dịch thu bằng tok_refund_fails thì hoàn tiền sẽ lỗi")
    void failsToRefundOnDemand() {
        Approved refundable = (Approved) payment.charge("key-1", new Money(400_000), "tok_ok");
        Approved notRefundable = (Approved) payment.charge("key-2", new Money(400_000), "tok_refund_fails");

        payment.refund(refundable.paymentReference(), new Money(400_000));
        assertThatThrownBy(() -> payment.refund(notRefundable.paymentReference(), new Money(400_000)))
                .isInstanceOf(PaymentUnavailableException.class);
    }
}
