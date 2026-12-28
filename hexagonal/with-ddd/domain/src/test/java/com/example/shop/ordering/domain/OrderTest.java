package com.example.shop.ordering.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.shop.sharedkernel.InvalidValueException;
import com.example.shop.sharedkernel.Money;
import com.example.shop.sharedkernel.Quantity;
import com.example.shop.sharedkernel.Sku;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Toàn bộ quy tắc của đơn được thử không cần database, không cần cả fake. */
@DisplayName("Aggregate Order")
class OrderTest {

    private final ProductSnapshot shirt =
            new ProductSnapshot(new Sku("AO"), "Áo", new Money(200_000));

    private final Order order =
            Order.createDraft(
                    new OrderNumber("ORD-00000001"),
                    new EmailAddress("an@example.com"),
                    new Address("An", "0901234567", "12 Lý Thường Kiệt", "Hà Nội"),
                    Instant.parse("2026-12-28T10:00:00Z"),
                    null);

    @Test
    @DisplayName("D9, R7, R8: Thêm lại cùng sản phẩm thì cộng số lượng, giữ giá cũ, tổng tính lại")
    void mergesLinesOfTheSameProduct() {
        order.addLine(shirt, new Quantity(1));
        order.addLine(new ProductSnapshot(shirt.sku(), "Áo", new Money(999_000)), new Quantity(2));

        assertThat(order.lines()).hasSize(1);
        assertThat(order.total()).isEqualTo(new Money(600_000));
    }

    @Test
    @DisplayName("D9, R4: Cộng dồn quá 10.000 thì bị chặn và đơn giữ nguyên")
    void limitsQuantityPerLine() {
        order.addLine(shirt, new Quantity(9_999));

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(2)))
                .isInstanceOf(QuantityLimitExceededException.class);
        assertThat(order.lines().getFirst().quantity()).isEqualTo(new Quantity(9_999));
    }

    @Test
    @DisplayName("D8: Danh sách dòng lấy ra không sửa được")
    void linesCannotBeChangedFromOutside() {
        order.addLine(shirt, new Quantity(1));

        assertThatThrownBy(() -> order.lines().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("D9, R2: Đơn đã xác nhận thì không thêm, không xoá dòng được")
    void confirmedOrderIsFrozen() {
        order.addLine(shirt, new Quantity(1));
        order.confirm("PAY-1");

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(1)))
                .isInstanceOf(OrderNotEditableException.class);
        assertThatThrownBy(() -> order.removeLine(shirt.sku()))
                .isInstanceOf(OrderNotEditableException.class);
    }

    @Test
    @DisplayName("D1, R3: Đơn nháp không nhảy thẳng sang xuất giao hay giao xong")
    void followsTheLifecycle() {
        order.addLine(shirt, new Quantity(1));

        assertThatThrownBy(order::ship).isInstanceOf(InvalidOrderStateException.class);
        assertThatThrownBy(order::deliver).isInstanceOf(InvalidOrderStateException.class);

        order.confirm("PAY-1");
        order.ship();
        assertThatThrownBy(order::cancel).isInstanceOf(InvalidOrderStateException.class);
        order.deliver();
        assertThat(order.status()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("D14, R11: Bị từ chối thanh toán thì không sửa dòng được, nhưng xác nhận lại được")
    void remembersFailedPayment() {
        order.addLine(shirt, new Quantity(1));
        order.markPaymentFailed();

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(1)))
                .isInstanceOf(OrderNotEditableException.class);
        order.confirm("PAY-1");
        assertThat(order.status()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("D16: Xác nhận đơn thì ghi nhận OrderConfirmed, lấy ra một lần là hết")
    void recordsAnEventWhenConfirmed() {
        order.addLine(shirt, new Quantity(2));

        order.confirm("PAY-1");

        assertThat(order.pullEvents())
                .containsExactly(
                        new OrderConfirmed(
                                order.number(), order.customerEmail(), new Money(400_000)));
        assertThat(order.pullEvents()).isEmpty();
    }

    @Test
    @DisplayName("D7: restore dựng lại đúng trạng thái đã lưu")
    void restoresAsStored() {
        Order restored =
                Order.restore(
                        order.number(),
                        order.customerEmail(),
                        order.shippingAddress(),
                        order.createdAt(),
                        List.of(),
                        null,
                        Money.ZERO,
                        OrderStatus.SHIPPED,
                        "PAY-1",
                        3L);

        assertThat(restored.status()).isEqualTo(OrderStatus.SHIPPED);
        // D16: đọc lại từ database không phải là một việc vừa xảy ra.
        assertThat(restored.pullEvents()).isEmpty();
        // D6: cùng mã là cùng một đơn, dù nội dung khác.
        assertThat(restored).isEqualTo(order);
    }

    @Test
    @DisplayName("D5: Giá trị không hợp lệ thì không tạo được Value Object")
    void valueObjectsAreAlwaysValid() {
        assertThatThrownBy(() -> new Money(-1)).isInstanceOf(InvalidValueException.class);
        assertThatThrownBy(() -> new Quantity(0)).isInstanceOf(InvalidValueException.class);
        assertThatThrownBy(() -> new EmailAddress("khong-phai-email"))
                .isInstanceOf(InvalidValueException.class);
    }
}
