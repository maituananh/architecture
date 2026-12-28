package com.example.shop.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.application.fake.InMemoryShop;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult.Confirmed;
import com.example.shop.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult.PaymentDeclined;
import com.example.shop.application.port.out.PaymentUnavailableException;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.exception.IdempotencyKeyReusedException;
import com.example.shop.domain.exception.InsufficientStockException;
import com.example.shop.domain.exception.InvalidOrderStateException;
import com.example.shop.domain.exception.OrderEmptyException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Xác nhận đơn")
class ConfirmOrderServiceTest {

    private final InMemoryShop shop = new InMemoryShop();

    @Test
    @DisplayName("R1, R3: Đơn nháp có dòng thì xác nhận được: thu tiền và giữ hàng")
    void confirmsOrder() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);

        ConfirmOrderResult result = shop.confirm(orderNumber, "key-1");

        assertThat(result).isInstanceOf(Confirmed.class);
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(shop.order(orderNumber).paymentReference()).isEqualTo("PAY-1");
        assertThat(shop.payment.chargedAmounts).containsExactly(400_000L);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }

    @Test
    @DisplayName("R1: Đơn chưa có dòng nào thì không xác nhận được")
    void rejectsEmptyOrder() {
        String orderNumber = shop.draftOrder();

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
                .isInstanceOf(OrderEmptyException.class);
    }

    @Test
    @DisplayName("R3: Đơn đã xác nhận thì không xác nhận lại bằng key khác")
    void rejectsSecondConfirmation() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);

        assertThatThrownBy(() -> shop.confirm(orderNumber, "another-key"))
                .isInstanceOf(InvalidOrderStateException.class);
        assertThat(shop.payment.chargedAmounts).hasSize(1);
    }

    @Test
    @DisplayName("R10: Một sản phẩm thiếu hàng thì không giữ gì và không gọi cổng thanh toán")
    void reservesEverythingOrNothing() {
        shop.productInStock("AO", 200_000, 10);
        shop.productInStock("QUAN", 350_000, 1);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.addLine(orderNumber, "QUAN", 5);

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(shop.stockOf("AO").reserved()).isZero();
        assertThat(shop.payment.chargedAmounts).isEmpty();
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.DRAFT);
    }

    @Test
    @DisplayName("R11: Bị từ chối thì trả về PaymentDeclined, đơn đã lưu PAYMENT_FAILED, hàng được trả lại")
    void remembersDeclinedPayment() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willDecline();

        ConfirmOrderResult result = shop.confirm(orderNumber, "key-1");

        assertThat(result).isInstanceOf(PaymentDeclined.class);
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.PAYMENT_FAILED);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("R3, R11: Sau khi bị từ chối, xác nhận lại bằng key mới thì được")
    void retriesAfterDecline() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willDecline();
        shop.confirm(orderNumber, "key-1");
        shop.payment.willApprove();

        assertThat(shop.confirm(orderNumber, "key-2")).isInstanceOf(Confirmed.class);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }

    @Test
    @DisplayName("Cổng thanh toán hỏng thì lỗi đi ra khỏi transaction, mọi thứ như chưa xảy ra")
    void rollsBackWhenPaymentIsUnavailable() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willBeUnavailable();

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.DRAFT);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("R12: Gửi lại cùng key thì nhận lại kết quả cũ, không gọi cổng thanh toán lần hai")
    void replaysConfirmation() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.confirm(orderNumber, "key-1");

        assertThat(shop.confirm(orderNumber, "key-1")).isInstanceOf(Confirmed.class);
        assertThat(shop.payment.chargedAmounts).hasSize(1);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }

    @Test
    @DisplayName("R12: Gửi lại key của lần bị từ chối thì vẫn là bị từ chối")
    void replaysDecline() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willDecline();
        shop.confirm(orderNumber, "key-1");
        shop.payment.willApprove();

        assertThat(shop.confirm(orderNumber, "key-1")).isInstanceOf(PaymentDeclined.class);
        assertThat(shop.payment.chargedAmounts).hasSize(1);
    }

    @Test
    @DisplayName("R12: Key đã dùng cho đơn khác thì bị từ chối")
    void rejectsKeyOfAnotherOrder() {
        shop.productInStock("AO", 200_000, 10);
        shop.confirm(shop.draftOrderWith("AO", 1), "key-1");
        String otherOrder = shop.draftOrderWith("AO", 1);

        assertThatThrownBy(() -> shop.confirm(otherOrder, "key-1"))
                .isInstanceOf(IdempotencyKeyReusedException.class);
        assertThat(shop.payment.chargedAmounts).hasSize(1);
    }
}
