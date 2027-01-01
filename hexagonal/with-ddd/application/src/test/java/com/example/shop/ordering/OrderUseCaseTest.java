package com.example.shop.ordering;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import com.example.shop.fake.InMemoryShop;
import com.example.shop.inventory.domain.InsufficientStockException;
import com.example.shop.ordering.api.OrderCancelledNotice;
import com.example.shop.ordering.api.OrderConfirmedNotice;
import com.example.shop.ordering.application.port.in.ConfirmOrderUseCase.ConfirmOrderResult;
import com.example.shop.ordering.application.port.out.PaymentUnavailableException;
import com.example.shop.ordering.domain.InvalidOrderStateException;
import com.example.shop.ordering.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test use case: kiểm tra việc ĐIỀU PHỐI (gọi đúng thứ, đúng thứ tự, lưu đúng, rollback đúng). Quy tắc của
 * riêng đơn hàng đã được thử ở test domain, không lặp lại ở đây.
 */
@DisplayName("Use case đơn hàng, không database")
class OrderUseCaseTest {

    private final InMemoryShop shop = new InMemoryShop();

    @BeforeEach
    void stockTheShelves() {
        shop.productInStock("AO", 200_000, 10);
    }

    @Test
    @DisplayName("D12: Xác nhận thì giữ hàng, thu tiền và lưu đơn")
    void confirmsOrder() {
        String orderNumber = shop.draftOrderWith("AO", 2);

        ConfirmOrderResult result = shop.confirm(orderNumber, "key-1");

        assertThat(result).isInstanceOf(ConfirmOrderResult.Confirmed.class);
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(shop.payment.chargedAmounts).containsExactly(400_000L);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }

    @Test
    @DisplayName("D14, R11: Bị từ chối là kết quả: đơn lưu PAYMENT_FAILED, hàng được trả lại")
    void remembersDeclinedPayment() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willDecline();

        ConfirmOrderResult result = shop.confirm(orderNumber, "key-1");

        assertThat(result).isInstanceOf(ConfirmOrderResult.PaymentDeclined.class);
        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.PAYMENT_FAILED);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("D12: Cổng thanh toán hỏng thì rollback, đơn vẫn nháp và không giữ hàng")
    void rollsBackWhenThePaymentGatewayFails() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.payment.willBeUnavailable();

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.DRAFT);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("D4, R10: Inventory từ chối giữ hàng thì không gọi cổng thanh toán")
    void doesNotChargeWhenStockIsShort() {
        String orderNumber = shop.draftOrderWith("AO", 11);

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(shop.payment.chargedAmounts).isEmpty();
    }

    @Test
    @DisplayName("R12: Gửi lại cùng Idempotency-Key thì không thu tiền lần hai")
    void doesNotChargeTwice() {
        String orderNumber = shop.draftOrderWith("AO", 2);

        shop.confirm(orderNumber, "key-1");
        ConfirmOrderResult again = shop.confirm(orderNumber, "key-1");

        assertThat(again).isInstanceOf(ConfirmOrderResult.Confirmed.class);
        assertThat(shop.payment.chargedAmounts).hasSize(1);
    }

    @Test
    @DisplayName("R3: Đơn đã xác nhận thì không bị thu tiền lần nữa")
    void neverChargesAConfirmedOrderAgain() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.confirm(orderNumber, "key-1");

        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-2"))
                .isInstanceOf(InvalidOrderStateException.class);

        // Mã lỗi và database đúng vẫn chưa đủ: rollback không lấy lại được tiền đã thu.
        assertThat(shop.payment.chargedAmounts).containsExactly(400_000L);
    }

    @Test
    @DisplayName("R14: Huỷ đơn đã xác nhận thì hoàn tiền và trả hàng")
    void refundsAndReleasesOnCancel() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.confirm(orderNumber, "key-1");

        shop.cancel(orderNumber);

        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(shop.payment.refundedAmounts).containsExactly(400_000L);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("R14: Hoàn tiền lỗi thì đơn vẫn CONFIRMED và hàng vẫn được giữ")
    void keepsTheOrderWhenRefundFails() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.confirm(orderNumber, "key-1");
        shop.payment.willBeUnavailable();

        assertThatThrownBy(() -> shop.cancel(orderNumber))
                .isInstanceOf(PaymentUnavailableException.class);

        assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
    }

    @Test
    @DisplayName("R9: Xuất giao thì trừ tồn thật và thôi giữ")
    void deductsStockOnShipment() {
        String orderNumber = shop.draftOrderWith("AO", 2);
        shop.confirm(orderNumber, "key-1");

        shop.ship(orderNumber);

        assertThat(shop.stockOf("AO").onHand()).isEqualTo(8);
        assertThat(shop.stockOf("AO").reserved()).isZero();
    }

    @Test
    @DisplayName("D16, D26: Chỉ đơn xác nhận thành công mới phát thông báo, gửi lại không phát thêm")
    void publishesOneNoticePerConfirmedOrder() {
        String orderNumber = shop.draftOrderWith("AO", 2);

        shop.confirm(orderNumber, "key-1");
        shop.confirm(orderNumber, "key-1");

        assertThat(shop.notices)
                .containsExactly(
                        new OrderConfirmedNotice(orderNumber, "an@example.com", 400_000));
    }

    @Test
    @DisplayName("D28: Huỷ đơn thì phát thông báo đơn đã huỷ")
    void publishesACancellationNotice() {
        String orderNumber = shop.draftOrderWith("AO", 2);

        shop.cancel(orderNumber);

        assertThat(shop.notices)
                .containsExactly(new OrderCancelledNotice(orderNumber, "an@example.com"));
    }
}
