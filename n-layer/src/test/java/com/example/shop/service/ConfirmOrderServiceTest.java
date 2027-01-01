package com.example.shop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.entity.Order;
import com.example.shop.entity.OrderLine;
import com.example.shop.entity.OrderStatus;
import com.example.shop.entity.PaymentAttempt;
import com.example.shop.entity.ShippingAddress;
import com.example.shop.error.BusinessException;
import com.example.shop.payment.ChargeResult;
import com.example.shop.payment.PaymentGateway;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Không Spring, không database: mọi thứ bên ngoài là bản giả trong bộ nhớ. */
@DisplayName("ConfirmOrderService")
class ConfirmOrderServiceTest {

    private final Order order = draftOrderWithTwoShirts();
    private final CountingGateway gateway = new CountingGateway();
    private final Map<String, Long> reserved = new HashMap<>();
    private final Map<String, PaymentAttempt> attempts = new HashMap<>();

    private final ConfirmOrderService service =
            new ConfirmOrderService(
                    new OrderStore() {
                        @Override
                        public Optional<Order> findForUpdate(String orderNumber) {
                            return Optional.of(order);
                        }

                        @Override
                        public Order save(Order saved) {
                            return saved;
                        }
                    },
                    new PaymentAttemptStore() {
                        @Override
                        public Optional<PaymentAttempt> findByKey(String key) {
                            return Optional.ofNullable(attempts.get(key));
                        }

                        @Override
                        public void add(PaymentAttempt attempt) {
                            attempts.put(attempt.getId(), attempt);
                        }
                    },
                    new StockReservations() {
                        @Override
                        public void reserve(Map<String, Long> quantityBySku) {
                            quantityBySku.forEach((sku, n) -> reserved.merge(sku, n, Long::sum));
                        }

                        @Override
                        public void release(Map<String, Long> quantityBySku) {
                            quantityBySku.forEach((sku, n) -> reserved.merge(sku, -n, Long::sum));
                        }
                    },
                    gateway);

    @Test
    @DisplayName("Đơn đã xác nhận, xác nhận lần nữa bằng key khác thì không thu tiền thêm")
    void confirmedOrderIsNotChargedAgain() {
        service.confirm("ORD-00000001", "key-1", "tok_ok");

        assertThatThrownBy(() -> service.confirm("ORD-00000001", "key-2", "tok_ok"))
                .isInstanceOf(BusinessException.class);

        assertThat(gateway.charges).isEqualTo(1);
    }

    @Test
    @DisplayName("Bị từ chối thì trả hàng đã giữ")
    void declinedPaymentReleasesStock() {
        service.confirm("ORD-00000001", "key-1", "tok_declined");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAYMENT_FAILED);
        assertThat(reserved).containsEntry("AO-THUN", 0L);
    }

    private static Order draftOrderWithTwoShirts() {
        Order order =
                new Order(
                        "ORD-00000001",
                        "an@example.com",
                        new ShippingAddress("An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội"),
                        Instant.parse("2027-01-01T00:00:00Z"));
        order.getLines().add(new OrderLine(order, "AO-THUN", "Áo thun", 200_000, 2));
        order.setTotal(400_000);
        // version do Hibernate đặt, không có setter. Đây là cái giá khi model vẫn là entity JPA.
        ReflectionTestUtils.setField(order, "version", 0L);
        return order;
    }

    private static final class CountingGateway implements PaymentGateway {

        private int charges;

        @Override
        public ChargeResult charge(String idempotencyKey, long amount, String paymentToken) {
            charges++;
            return paymentToken.equals("tok_ok")
                    ? new ChargeResult.Approved("PAY-" + charges)
                    : new ChargeResult.Declined("Thẻ bị từ chối.");
        }

        @Override
        public void refund(String paymentReference, long amount) {}
    }
}
