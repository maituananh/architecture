package com.example.shop.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.application.fake.InMemoryShop;
import com.example.shop.application.port.out.PaymentUnavailableException;
import com.example.shop.domain.OrderStatus;
import com.example.shop.domain.exception.InvalidOrderStateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Vòng đời đơn")
class OrderLifecycleTest {

    private final InMemoryShop shop = new InMemoryShop();

    @Test
    @DisplayName("R3: Xác nhận rồi mới xuất giao, xuất giao rồi mới giao xong")
    void followsTheHappyPath() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);

        assertThat(shop.ship(orderNumber).status()).isEqualTo(OrderStatus.SHIPPED);
        assertThat(shop.deliver(orderNumber).status()).isEqualTo(OrderStatus.DELIVERED);
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("R3: Không xuất giao đơn nháp, không giao xong đơn chưa xuất giao")
    void rejectsSkippingSteps() {
        shop.productInStock("AO", 200_000, 10);
        String draft = shop.draftOrderWith("AO", 1);
        String confirmed = shop.confirmedOrderWith("AO", 1);

        assertThatThrownBy(() -> shop.ship(draft)).isInstanceOf(InvalidOrderStateException.class);
        assertThatThrownBy(() -> shop.deliver(confirmed))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    @DisplayName("R3: Từ khi xuất giao trở đi, hoặc đã huỷ rồi, thì không huỷ được")
    void rejectsCancellingTooLate() {
        shop.productInStock("AO", 200_000, 10);
        String shipped = shop.confirmedOrderWith("AO", 1);
        shop.ship(shipped);
        String cancelled = shop.draftOrder();
        shop.cancel(cancelled);

        assertThatThrownBy(() -> shop.cancel(shipped))
                .isInstanceOf(InvalidOrderStateException.class);
        assertThatThrownBy(() -> shop.cancel(cancelled))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    @DisplayName("R9: Xuất giao trừ tồn thật và thôi giữ, khả dụng không đổi")
    void takesStockOutWhenShipping() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);
        assertThat(shop.stockOf("AO").available()).isEqualTo(8);

        shop.ship(orderNumber);

        assertThat(shop.stockOf("AO").onHand()).isEqualTo(8);
        assertThat(shop.stockOf("AO").reserved()).isZero();
        assertThat(shop.stockOf("AO").available()).isEqualTo(8);
    }

    @Test
    @DisplayName("Huỷ đơn nháp thì không có gì phải hoàn")
    void cancelsDraft() {
        String orderNumber = shop.draftOrder();

        assertThat(shop.cancel(orderNumber).status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(shop.payment.refundedAmounts).isEmpty();
    }

    @Test
    @DisplayName("Huỷ đơn bị từ chối thanh toán thì không hoàn tiền, không trả hàng lần nữa")
    void cancelsPaymentFailedOrder() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willDecline();
        shop.confirm(orderNumber, "key-1");

        assertThat(shop.cancel(orderNumber).status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(shop.payment.refundedAmounts).isEmpty();
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("R14: Huỷ đơn đã thu tiền thì hoàn đủ tiền và trả lại hàng đang giữ")
    void refundsWhenCancellingConfirmedOrder() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);

        assertThat(shop.cancel(orderNumber).status()).isEqualTo(OrderStatus.CANCELLED);

        assertThat(shop.payment.refundedAmounts).containsExactly(400_000L);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("R14: Hoàn tiền lỗi thì đơn vẫn CONFIRMED và vẫn giữ hàng")
    void keepsOrderWhenRefundFails() {
        shop.productInStock("AO", 200_000, 10);
        String orderNumber = shop.confirmedOrderWith("AO", 2);
        shop.payment.willBeUnavailable();

        assertThatThrownBy(() -> shop.cancel(orderNumber))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }
}
